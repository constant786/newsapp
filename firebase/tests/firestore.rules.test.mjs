import { readFileSync } from 'node:fs';
import { describe, it, before, after, beforeEach } from 'node:test';
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} from '@firebase/rules-unit-testing';
import {
  doc,
  getDoc,
  getDocs,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  writeBatch,
  Timestamp,
} from 'firebase/firestore';

const PROJECT_ID = 'chakri-barta-rules-test';
const OWNER_UID = 'owner-uid-approved-001';
const NON_OWNER_UID = 'random-signed-in-user-999';

const rawRules = readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8');
const configuredRules = rawRules.replaceAll('__REPLACE_WITH_APPROVED_OWNER_UID__', OWNER_UID);

function validDraftPayload(overrides = {}) {
  const now = Timestamp.now();
  return {
    headlineBn: 'পশ্চিমবঙ্গ পুলিশ কনস্টেবল নিয়োগ ২০২৬ (ডেমো)',
    summaryBn: 'মোট ১০,০০০ শূন্যপদে আবেদন শুরু হয়েছে।\nঅনলাইনে আবেদন করা যাবে অফিশিয়াল পোর্টালে।',
    agency: 'WBPRB',
    type: 'RECRUITMENT',
    deadline: null,
    officialUrl: 'https://prb.wb.gov.in/notice/demo-2026',
    isDemo: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPublishedPayload(overrides = {}) {
  const now = Timestamp.now();
  return {
    ...validDraftPayload(),
    publishedAt: now,
    ...overrides,
  };
}

let testEnv;

describe('Firestore Security Rules (Chakri Barta Phase 1)', () => {
  before(async () => {
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        rules: configuredRules,
        host: '127.0.0.1',
        port: 8080,
      },
    });
  });

  after(async () => {
    await testEnv.cleanup();
  });

  beforeEach(async () => {
    await testEnv.clearFirestore();
    await testEnv.withSecurityRulesDisabled(async (context) => {
      const db = context.firestore();
      await setDoc(doc(db, 'published_notices', 'pub-1'), validPublishedPayload());
      await setDoc(doc(db, 'draft_notices', 'draft-1'), validDraftPayload());
    });
  });

  describe('Unauthenticated guest access', () => {
    it('can read and list published_notices', async () => {
      const db = testEnv.unauthenticatedContext().firestore();
      await assertSucceeds(getDoc(doc(db, 'published_notices', 'pub-1')));
      await assertSucceeds(getDocs(collection(db, 'published_notices')));
    });

    it('cannot write, update, or delete published_notices', async () => {
      const db = testEnv.unauthenticatedContext().firestore();
      await assertFails(setDoc(doc(db, 'published_notices', 'pub-2'), validPublishedPayload()));
      await assertFails(updateDoc(doc(db, 'published_notices', 'pub-1'), { agency: 'HACK' }));
      await assertFails(deleteDoc(doc(db, 'published_notices', 'pub-1')));
    });

    it('cannot read, list, or write draft_notices', async () => {
      const db = testEnv.unauthenticatedContext().firestore();
      await assertFails(getDoc(doc(db, 'draft_notices', 'draft-1')));
      await assertFails(getDocs(collection(db, 'draft_notices')));
      await assertFails(setDoc(doc(db, 'draft_notices', 'draft-2'), validDraftPayload()));
      await assertFails(deleteDoc(doc(db, 'draft_notices', 'draft-1')));
    });

    it('is denied access to arbitrary collections by default', async () => {
      const db = testEnv.unauthenticatedContext().firestore();
      await assertFails(getDoc(doc(db, 'admin_secrets', 'config')));
      await assertFails(setDoc(doc(db, 'admin_secrets', 'config'), { x: 1 }));
    });
  });

  describe('Signed-in non-owner access', () => {
    it('can read and list published_notices', async () => {
      const db = testEnv.authenticatedContext(NON_OWNER_UID).firestore();
      await assertSucceeds(getDoc(doc(db, 'published_notices', 'pub-1')));
      await assertSucceeds(getDocs(collection(db, 'published_notices')));
    });

    it('cannot write, update, or delete published_notices', async () => {
      const db = testEnv.authenticatedContext(NON_OWNER_UID).firestore();
      await assertFails(setDoc(doc(db, 'published_notices', 'pub-2'), validPublishedPayload()));
      await assertFails(updateDoc(doc(db, 'published_notices', 'pub-1'), { agency: 'OTHER' }));
      await assertFails(deleteDoc(doc(db, 'published_notices', 'pub-1')));
    });

    it('cannot read, list, or write draft_notices', async () => {
      const db = testEnv.authenticatedContext(NON_OWNER_UID).firestore();
      await assertFails(getDoc(doc(db, 'draft_notices', 'draft-1')));
      await assertFails(getDocs(collection(db, 'draft_notices')));
      await assertFails(setDoc(doc(db, 'draft_notices', 'draft-2'), validDraftPayload()));
      await assertFails(deleteDoc(doc(db, 'draft_notices', 'draft-1')));
    });

    it('is denied access to arbitrary collections by default', async () => {
      const db = testEnv.authenticatedContext(NON_OWNER_UID).firestore();
      await assertFails(getDoc(doc(db, 'other_collection', 'item-1')));
      await assertFails(setDoc(doc(db, 'other_collection', 'item-1'), { ok: true }));
    });
  });

  describe('Approved owner access', () => {
    it('can create, read, update, and delete draft_notices', async () => {
      const db = testEnv.authenticatedContext(OWNER_UID).firestore();
      await assertSucceeds(getDoc(doc(db, 'draft_notices', 'draft-1')));
      await assertSucceeds(getDocs(collection(db, 'draft_notices')));
      await assertSucceeds(setDoc(doc(db, 'draft_notices', 'draft-2'), validDraftPayload({ deadline: '2026-12-31' })));
      await assertSucceeds(updateDoc(doc(db, 'draft_notices', 'draft-2'), {
        agency: 'WBPSC',
        updatedAt: Timestamp.now(),
      }));
      await assertSucceeds(deleteDoc(doc(db, 'draft_notices', 'draft-2')));
    });

    it('can publish a draft and unpublish without duplicates using a batch', async () => {
      const db = testEnv.authenticatedContext(OWNER_UID).firestore();

      // Publish draft-1 -> published_notices/draft-1 and delete draft_notices/draft-1
      const publishBatch = writeBatch(db);
      publishBatch.set(doc(db, 'published_notices', 'draft-1'), validPublishedPayload());
      publishBatch.delete(doc(db, 'draft_notices', 'draft-1'));
      await assertSucceeds(publishBatch.commit());

      // Unpublish published_notices/draft-1 -> draft_notices/draft-1
      const unpublishBatch = writeBatch(db);
      unpublishBatch.set(doc(db, 'draft_notices', 'draft-1'), validDraftPayload());
      unpublishBatch.delete(doc(db, 'published_notices', 'draft-1'));
      await assertSucceeds(unpublishBatch.commit());
    });

    it('rejects invalid notice payloads even from the owner', async () => {
      const db = testEnv.authenticatedContext(OWNER_UID).firestore();
      // Invalid notice type
      await assertFails(setDoc(doc(db, 'published_notices', 'bad-1'), validPublishedPayload({ type: 'INVALID' })));
      // Invalid URL scheme
      await assertFails(setDoc(doc(db, 'published_notices', 'bad-2'), validPublishedPayload({ officialUrl: 'javascript:alert(1)' })));
      // Malformed deadline
      await assertFails(setDoc(doc(db, 'published_notices', 'bad-3'), validPublishedPayload({ deadline: '31/12/2026' })));
      // Missing publishedAt on published_notices
      await assertFails(setDoc(doc(db, 'published_notices', 'bad-4'), validDraftPayload()));
    });

    it('is still denied access to arbitrary collections by default', async () => {
      const db = testEnv.authenticatedContext(OWNER_UID).firestore();
      await assertFails(setDoc(doc(db, 'unlisted_collection', 'x'), { a: 1 }));
    });
  });

  describe('Placeholder UID safety guard', () => {
    it('denies owner writes if placeholder UID was never replaced', async () => {
      const unconfiguredEnv = await initializeTestEnvironment({
        projectId: 'chakri-barta-unconfigured-test',
        firestore: {
          rules: rawRules,
          host: '127.0.0.1',
          port: 8080,
        },
      });
      try {
        const db = unconfiguredEnv
          .authenticatedContext('__REPLACE_WITH_APPROVED_OWNER_UID__')
          .firestore();
        await assertFails(setDoc(doc(db, 'published_notices', 'blocked'), validPublishedPayload()));
        await assertFails(getDocs(collection(db, 'draft_notices')));
      } finally {
        await unconfiguredEnv.cleanup();
      }
    });
  });
});
