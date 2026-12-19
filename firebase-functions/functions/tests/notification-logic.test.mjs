import { describe, it } from 'node:test';
import assert from 'node:assert/strict';
import logic from '../notification-logic.js';

const {
  TOPIC_JOB_UPDATES,
  CHANNEL_ID,
  NOTIFICATION_TITLE,
  DELIVERIES_COLLECTION,
  buildFcmMessage,
  processPublishedNoticeCreated,
} = logic;

function createFakeFirestore() {
  const store = new Map();
  return {
    store,
    collection(colName) {
      return {
        doc(docId) {
          const key = `${colName}/${docId}`;
          return {
            async create(value) {
              if (store.has(key)) {
                const err = new Error(`Document already exists: ${key}`);
                err.code = 6; // gRPC ALREADY_EXISTS
                throw err;
              }
              store.set(key, { ...value });
            },
            async update(patch) {
              const current = store.get(key) || {};
              store.set(key, { ...current, ...patch });
            },
          };
        },
      };
    },
  };
}

function createSilentLogger() {
  return { info() {}, warn() {}, error() {} };
}

describe('Chakri Barta push notification Cloud Function logic', () => {
  it('sends to single TEST_FCM_TOKEN when configured (not topic broadcast)', async () => {
    const db = createFakeFirestore();
    const sent = [];
    const messaging = {
      async send(msg) {
        sent.push(msg);
        return 'projects/test/messages/msg-1';
      },
    };

    const result = await processPublishedNoticeCreated({
      noticeId: 'notice-101',
      data: {
        headlineBn: 'WBPSC ক্লার্কশিপ ২০২৬ বিজ্ঞপ্তি প্রকাশিত',
        summaryBn: 'অনলাইনে আবেদন শুরু হয়েছে।',
        agency: 'WBPSC',
        isDemo: false,
      },
      db,
      messaging,
      testToken: 'fake-device-token-123',
      logger: createSilentLogger(),
    });

    assert.equal(result.status, 'sent');
    assert.equal(result.mode, 'test_token');
    assert.equal(sent.length, 1);
    assert.equal(sent[0].token, 'fake-device-token-123');
    assert.equal(sent[0].topic, undefined);
    assert.equal(sent[0].notification.title, NOTIFICATION_TITLE);
    assert.equal(sent[0].notification.body, 'WBPSC ক্লার্কশিপ ২০২৬ বিজ্ঞপ্তি প্রকাশিত');
    assert.equal(sent[0].android.notification.channelId, CHANNEL_ID);
    assert.equal(sent[0].android.notification.tag, 'notice-101');
    assert.deepEqual(sent[0].data, { noticeId: 'notice-101' });

    const record = db.store.get(`${DELIVERIES_COLLECTION}/notice-101`);
    assert.equal(record.status, 'sent');
    assert.equal(record.mode, 'test_token');
  });

  it('does not send or reserve a notice when no test token or public opt-in is configured', async () => {
    const db = createFakeFirestore();
    const result = await processPublishedNoticeCreated({
      noticeId: 'unconfigured',
      data: { headlineBn: 'Valid notice', isDemo: false },
      db,
      messaging: { async send() { assert.fail('Unexpected broadcast'); } },
      logger: createSilentLogger(),
    });
    assert.deepEqual(result, { status: 'skipped', reason: 'push_disabled' });
    assert.equal(db.store.size, 0);
  });

  it('sends to the public job_updates topic only when explicitly enabled', async () => {
    const db = createFakeFirestore();
    const sent = [];
    const messaging = {
      async send(msg) {
        sent.push(msg);
        return 'projects/test/messages/msg-2';
      },
    };

    const result = await processPublishedNoticeCreated({
      noticeId: 'notice-102',
      data: {
        headlineBn: 'SSC CGL ২০২৬ নতুন বিজ্ঞপ্তি',
        isDemo: false,
      },
      db,
      messaging,
      testToken: '',
      allowTopic: true,
      logger: createSilentLogger(),
    });

    assert.equal(result.status, 'sent');
    assert.equal(result.mode, 'topic');
    assert.equal(sent.length, 1);
    assert.equal(sent[0].topic, TOPIC_JOB_UPDATES);
    assert.equal(sent[0].token, undefined);
  });

  it('never sends for demo notices (isDemo: true)', async () => {
    const db = createFakeFirestore();
    const sent = [];
    const messaging = {
      async send(msg) {
        sent.push(msg);
        return 'should-not-happen';
      },
    };

    const result = await processPublishedNoticeCreated({
      noticeId: 'demo-1',
      data: {
        headlineBn: 'ডেমো বিজ্ঞপ্তি',
        isDemo: true,
      },
      db,
      messaging,
      testToken: 'fake-device-token-123',
      logger: createSilentLogger(),
    });

    assert.equal(result.status, 'skipped');
    assert.equal(result.reason, 'demo_notice');
    assert.equal(sent.length, 0);
    assert.equal(db.store.size, 0);
  });

  it('never sends when headlineBn is missing or blank', async () => {
    const db = createFakeFirestore();
    const sent = [];
    const messaging = { async send(msg) { sent.push(msg); return 'x'; } };

    const result = await processPublishedNoticeCreated({
      noticeId: 'blank-1',
      data: { headlineBn: '   ', isDemo: false },
      db,
      messaging,
      logger: createSilentLogger(),
    });

    assert.equal(result.status, 'skipped');
    assert.equal(result.reason, 'missing_headline');
    assert.equal(sent.length, 0);
    assert.equal(db.store.size, 0);
  });

  it('guards against duplicate trigger delivery and unpublish->republish of the same noticeId', async () => {
    const db = createFakeFirestore();
    const sent = [];
    const messaging = {
      async send(msg) {
        sent.push(msg);
        return `msg-${sent.length}`;
      },
    };

    const payload = {
      noticeId: 'notice-dup-1',
      data: { headlineBn: 'রেলওয়ে নিয়োগ ২০২৬', isDemo: false },
      db,
      messaging,
      testToken: 'fake-device-token-123',
      logger: createSilentLogger(),
    };

    const first = await processPublishedNoticeCreated(payload);
    const second = await processPublishedNoticeCreated(payload);

    assert.equal(first.status, 'sent');
    assert.equal(second.status, 'skipped');
    assert.equal(second.reason, 'duplicate_or_republished');
    assert.equal(sent.length, 1);
  });

  it('records failed status if FCM send throws', async () => {
    const db = createFakeFirestore();
    const messaging = {
      async send() {
        throw new Error('FCM temporary outage');
      },
    };

    await assert.rejects(
      () =>
        processPublishedNoticeCreated({
          noticeId: 'notice-fail-1',
          data: { headlineBn: 'ব্যাংক নিয়োগ ২০২৬', isDemo: false },
          db,
          messaging,
          testToken: 'fake-device-token-123',
          logger: createSilentLogger(),
        }),
      /FCM temporary outage/
    );

    const record = db.store.get(`${DELIVERIES_COLLECTION}/notice-fail-1`);
    assert.equal(record.status, 'failed');
    assert.match(record.error, /FCM temporary outage/);
  });

  it('includes no private data in the FCM payload', () => {
    const msg = buildFcmMessage({
      noticeId: 'pub-55',
      headlineBn: 'পাবলিক হেডলাইন',
      testToken: '',
    });

    assert.deepEqual(Object.keys(msg.data), ['noticeId']);
    assert.deepEqual(Object.keys(msg.notification), ['title', 'body']);
  });
});
