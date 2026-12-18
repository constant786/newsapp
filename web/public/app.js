import { initializeApp } from 'https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js';
import {
  getAuth,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  signOut,
} from 'https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js';
import {
  getFirestore,
  collection,
  doc,
  getDocs,
  setDoc,
  deleteDoc,
  writeBatch,
  query,
  orderBy,
  serverTimestamp,
} from 'https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js';
import {
  validateNoticeInput,
  buildNoticeDocument,
  getNoticeTypeMeta,
  formatDeadlineDisplay,
} from './notice-logic.js';

const els = {
  statusBanner: document.getElementById('statusBanner'),
  configErrorSection: document.getElementById('configErrorSection'),
  authSection: document.getElementById('authSection'),
  unauthorizedSection: document.getElementById('unauthorizedSection'),
  unauthorizedUid: document.getElementById('unauthorizedUid'),
  adminWorkspace: document.getElementById('adminWorkspace'),
  ownerEmailDisplay: document.getElementById('ownerEmailDisplay'),
  signOutBtn: document.getElementById('signOutBtn'),

  loginForm: document.getElementById('loginForm'),
  loginEmail: document.getElementById('loginEmail'),
  loginPassword: document.getElementById('loginPassword'),
  loginSubmitBtn: document.getElementById('loginSubmitBtn'),

  newNoticeBtn: document.getElementById('newNoticeBtn'),
  tabs: Array.from(document.querySelectorAll('.tab')),
  tabPanels: {
    editor: document.getElementById('tab-editor'),
    preview: document.getElementById('tab-preview'),
    lists: document.getElementById('tab-lists'),
  },

  editorHeading: document.getElementById('editorHeading'),
  editingBadge: document.getElementById('editingBadge'),
  noticeForm: document.getElementById('noticeForm'),
  headlineBn: document.getElementById('headlineBn'),
  summaryBn: document.getElementById('summaryBn'),
  agency: document.getElementById('agency'),
  type: document.getElementById('type'),
  deadline: document.getElementById('deadline'),
  clearDeadlineBtn: document.getElementById('clearDeadlineBtn'),
  officialUrl: document.getElementById('officialUrl'),
  isDemo: document.getElementById('isDemo'),

  previewBtn: document.getElementById('previewBtn'),
  saveDraftBtn: document.getElementById('saveDraftBtn'),
  publishBtn: document.getElementById('publishBtn'),
  unpublishBtn: document.getElementById('unpublishBtn'),
  backToEditorBtn: document.getElementById('backToEditorBtn'),
  previewPublishBtn: document.getElementById('previewPublishBtn'),
  refreshListsBtn: document.getElementById('refreshListsBtn'),

  previewDemoBadge: document.getElementById('previewDemoBadge'),
  previewTypeBadge: document.getElementById('previewTypeBadge'),
  previewAgencyBadge: document.getElementById('previewAgencyBadge'),
  previewHeadline: document.getElementById('previewHeadline'),
  previewSummary: document.getElementById('previewSummary'),
  previewDeadline: document.getElementById('previewDeadline'),
  previewLink: document.getElementById('previewLink'),

  publishedCount: document.getElementById('publishedCount'),
  draftCount: document.getElementById('draftCount'),
  publishedList: document.getElementById('publishedList'),
  draftList: document.getElementById('draftList'),
};

let auth;
let db;
let isBusy = false;

// Active notice state ensures editing and unpublishing reuse the exact same ID (no duplicates).
const editorState = {
  noticeId: null,
  sourceCollection: null, // null | 'draft_notices' | 'published_notices'
  createdAt: null,
  publishedAt: null,
};

const listsState = {
  published: [],
  drafts: [],
};

function showStatus(message, kind = 'info') {
  els.statusBanner.textContent = message;
  els.statusBanner.className = `status-banner ${kind}`;
  els.statusBanner.classList.remove('hidden');
}

function clearStatus() {
  els.statusBanner.classList.add('hidden');
  els.statusBanner.textContent = '';
}

function setBusy(busy) {
  isBusy = busy;
  const buttons = [
    els.saveDraftBtn,
    els.publishBtn,
    els.unpublishBtn,
    els.previewPublishBtn,
    els.refreshListsBtn,
  ];
  buttons.forEach((btn) => {
    if (btn) btn.disabled = busy;
  });
}

function switchTab(tabName) {
  els.tabs.forEach((tab) => {
    tab.classList.toggle('active', tab.dataset.tab === tabName);
  });
  Object.entries(els.tabPanels).forEach(([key, panel]) => {
    panel.classList.toggle('hidden', key !== tabName);
  });
  if (tabName === 'preview') {
    updatePreview();
  }
}

function getFormValues() {
  return {
    headlineBn: els.headlineBn.value,
    summaryBn: els.summaryBn.value,
    agency: els.agency.value,
    type: els.type.value,
    deadline: els.deadline.value,
    officialUrl: els.officialUrl.value,
    isDemo: els.isDemo.checked,
  };
}

function resetEditor() {
  editorState.noticeId = null;
  editorState.sourceCollection = null;
  editorState.createdAt = null;
  editorState.publishedAt = null;

  els.noticeForm.reset();
  els.type.value = 'RECRUITMENT';
  els.isDemo.checked = false;
  syncEditorChrome();
  updatePreview();
}

function loadNoticeIntoEditor(notice, sourceCollection) {
  editorState.noticeId = notice.id;
  editorState.sourceCollection = sourceCollection;
  editorState.createdAt = notice.createdAt ?? null;
  editorState.publishedAt = notice.publishedAt ?? null;

  els.headlineBn.value = notice.headlineBn ?? '';
  els.summaryBn.value = notice.summaryBn ?? '';
  els.agency.value = notice.agency ?? '';
  els.type.value = notice.type ?? 'RECRUITMENT';
  els.deadline.value = notice.deadline ?? '';
  els.officialUrl.value = notice.officialUrl ?? '';
  els.isDemo.checked = Boolean(notice.isDemo);

  syncEditorChrome();
  updatePreview();
  switchTab('editor');
  clearStatus();
}

function syncEditorChrome() {
  const isPublished = editorState.sourceCollection === 'published_notices';
  const isDraft = editorState.sourceCollection === 'draft_notices';

  if (isPublished) {
    els.editorHeading.textContent = 'Edit Published Notice';
    els.editingBadge.textContent = 'Published';
    els.editingBadge.className = 'pill pill-published';
    els.publishBtn.textContent = 'Update Published';
    els.previewPublishBtn.textContent = 'Update Published Notice';
    els.saveDraftBtn.classList.add('hidden');
    els.unpublishBtn.classList.remove('hidden');
  } else if (isDraft) {
    els.editorHeading.textContent = 'Edit Draft Notice';
    els.editingBadge.textContent = 'Draft';
    els.editingBadge.className = 'pill pill-neutral';
    els.publishBtn.textContent = 'Publish';
    els.previewPublishBtn.textContent = 'Publish Notice';
    els.saveDraftBtn.classList.remove('hidden');
    els.unpublishBtn.classList.add('hidden');
  } else {
    els.editorHeading.textContent = 'Add Notice';
    els.editingBadge.textContent = 'New Draft';
    els.editingBadge.className = 'pill pill-neutral';
    els.publishBtn.textContent = 'Publish';
    els.previewPublishBtn.textContent = 'Publish Notice';
    els.saveDraftBtn.classList.remove('hidden');
    els.unpublishBtn.classList.add('hidden');
  }
}

function updatePreview() {
  const raw = getFormValues();
  const typeMeta = getNoticeTypeMeta(raw.type);

  els.previewDemoBadge.classList.toggle('hidden', !raw.isDemo);
  els.previewTypeBadge.textContent = typeMeta.labelBn;
  els.previewAgencyBadge.textContent = raw.agency.trim() || 'AGENCY';
  els.previewHeadline.textContent = raw.headlineBn.trim() || 'বাংলা শিরোনাম এখানে দেখাবে';
  els.previewSummary.textContent = raw.summaryBn.trim() || 'দুই লাইনের সংক্ষিপ্ত বিবরণ এখানে দেখাবে।';
  els.previewDeadline.textContent = formatDeadlineDisplay(raw.deadline.trim() || null);

  const safeUrl = raw.officialUrl.trim();
  els.previewLink.href = /^https?:\/\//i.test(safeUrl) ? safeUrl : '#';
}

function ensureNoticeId() {
  if (!editorState.noticeId) {
    editorState.noticeId = doc(collection(db, 'published_notices')).id;
  }
  return editorState.noticeId;
}

async function handleSaveDraft() {
  if (isBusy) return;
  clearStatus();

  const validation = validateNoticeInput(getFormValues());
  if (!validation.valid) {
    showStatus(validation.errors.join(' '), 'error');
    return;
  }

  const noticeId = ensureNoticeId();
  const payload = buildNoticeDocument(validation.normalized, {
    nowToken: serverTimestamp(),
    existingCreatedAt: editorState.createdAt,
    existingPublishedAt: editorState.publishedAt,
    forPublish: false,
  });

  setBusy(true);
  try {
    await setDoc(doc(db, 'draft_notices', noticeId), payload);
    editorState.sourceCollection = 'draft_notices';
    syncEditorChrome();
    showStatus('Draft saved successfully.', 'success');
    await loadAllNotices();
  } catch (err) {
    showStatus(`Failed to save draft: ${err.message}`, 'error');
  } finally {
    setBusy(false);
  }
}

async function handlePublish() {
  if (isBusy) return;
  clearStatus();

  const validation = validateNoticeInput(getFormValues());
  if (!validation.valid) {
    showStatus(validation.errors.join(' '), 'error');
    return;
  }

  const noticeId = ensureNoticeId();
  const wasPublished = editorState.sourceCollection === 'published_notices';
  const payload = buildNoticeDocument(validation.normalized, {
    nowToken: serverTimestamp(),
    existingCreatedAt: editorState.createdAt,
    existingPublishedAt: wasPublished ? editorState.publishedAt : null,
    forPublish: true,
  });

  setBusy(true);
  try {
    const batch = writeBatch(db);
    batch.set(doc(db, 'published_notices', noticeId), payload);
    // Remove any draft with the same ID so publishing never leaves a duplicate.
    batch.delete(doc(db, 'draft_notices', noticeId));
    await batch.commit();

    editorState.sourceCollection = 'published_notices';
    syncEditorChrome();
    showStatus(
      wasPublished
        ? 'Published notice updated without creating a duplicate.'
        : 'Notice published. Pull to refresh in the Android app to see it.',
      'success'
    );
    await loadAllNotices();
  } catch (err) {
    showStatus(`Publish failed: ${err.message}`, 'error');
  } finally {
    setBusy(false);
  }
}

async function handleUnpublish(targetNotice = null) {
  if (isBusy) return;
  clearStatus();

  const noticeId = targetNotice?.id ?? editorState.noticeId;
  if (!noticeId) return;

  const source = targetNotice ?? {
    ...validateNoticeInput(getFormValues()).normalized,
    createdAt: editorState.createdAt,
    publishedAt: editorState.publishedAt,
  };

  const validation = validateNoticeInput(source);
  if (!validation.valid) {
    showStatus(validation.errors.join(' '), 'error');
    return;
  }

  const draftPayload = buildNoticeDocument(validation.normalized, {
    nowToken: serverTimestamp(),
    existingCreatedAt: source.createdAt ?? null,
    existingPublishedAt: null,
    forPublish: false,
  });

  setBusy(true);
  try {
    const batch = writeBatch(db);
    batch.set(doc(db, 'draft_notices', noticeId), draftPayload);
    batch.delete(doc(db, 'published_notices', noticeId));
    await batch.commit();

    if (editorState.noticeId === noticeId) {
      editorState.sourceCollection = 'draft_notices';
      editorState.publishedAt = null;
      syncEditorChrome();
    }
    showStatus('Notice unpublished and moved back to Drafts (no duplicate).', 'success');
    await loadAllNotices();
  } catch (err) {
    showStatus(`Unpublish failed: ${err.message}`, 'error');
  } finally {
    setBusy(false);
  }
}

async function handleDeleteDraft(noticeId) {
  if (isBusy) return;
  clearStatus();
  setBusy(true);
  try {
    await deleteDoc(doc(db, 'draft_notices', noticeId));
    if (editorState.noticeId === noticeId && editorState.sourceCollection === 'draft_notices') {
      resetEditor();
    }
    showStatus('Draft deleted.', 'success');
    await loadAllNotices();
  } catch (err) {
    showStatus(`Failed to delete draft: ${err.message}`, 'error');
  } finally {
    setBusy(false);
  }
}

function renderNoticeList(container, items, collectionName) {
  container.innerHTML = '';
  if (!items.length) {
    const empty = document.createElement('p');
    empty.className = 'muted';
    empty.textContent = collectionName === 'published_notices'
      ? 'No published notices yet.'
      : 'No drafts saved.';
    container.appendChild(empty);
    return;
  }

  items.forEach((item) => {
    const card = document.createElement('article');
    card.className = 'notice-item';

    const head = document.createElement('div');
    head.className = 'notice-item-head';

    const title = document.createElement('h3');
    title.className = 'notice-item-title';
    title.textContent = item.headlineBn;
    head.appendChild(title);

    if (item.isDemo) {
      const demoPill = document.createElement('span');
      demoPill.className = 'pill pill-demo';
      demoPill.textContent = 'DEMO';
      head.appendChild(demoPill);
    }

    const meta = document.createElement('div');
    meta.className = 'notice-item-meta';
    const typeMeta = getNoticeTypeMeta(item.type);
    meta.textContent = `${item.agency} • ${typeMeta.labelBn} • শেষ তারিখ: ${formatDeadlineDisplay(item.deadline)}`;

    const actions = document.createElement('div');
    actions.className = 'notice-item-actions';

    const editBtn = document.createElement('button');
    editBtn.type = 'button';
    editBtn.className = 'btn btn-secondary btn-sm';
    editBtn.textContent = 'Edit';
    editBtn.addEventListener('click', () => loadNoticeIntoEditor(item, collectionName));
    actions.appendChild(editBtn);

    if (collectionName === 'published_notices') {
      const unpubBtn = document.createElement('button');
      unpubBtn.type = 'button';
      unpubBtn.className = 'btn btn-danger btn-sm';
      unpubBtn.textContent = 'Unpublish';
      unpubBtn.addEventListener('click', () => handleUnpublish(item));
      actions.appendChild(unpubBtn);
    } else {
      const delBtn = document.createElement('button');
      delBtn.type = 'button';
      delBtn.className = 'btn btn-danger btn-sm';
      delBtn.textContent = 'Delete Draft';
      delBtn.addEventListener('click', () => handleDeleteDraft(item.id));
      actions.appendChild(delBtn);
    }

    card.appendChild(head);
    card.appendChild(meta);
    card.appendChild(actions);
    container.appendChild(card);
  });
}

async function loadAllNotices() {
  const [draftSnap, pubSnap] = await Promise.all([
    getDocs(query(collection(db, 'draft_notices'), orderBy('updatedAt', 'desc'))),
    getDocs(query(collection(db, 'published_notices'), orderBy('publishedAt', 'desc'))),
  ]);

  listsState.drafts = draftSnap.docs.map((d) => ({ id: d.id, ...d.data() }));
  listsState.published = pubSnap.docs.map((d) => ({ id: d.id, ...d.data() }));

  els.draftCount.textContent = String(listsState.drafts.length);
  els.publishedCount.textContent = String(listsState.published.length);

  renderNoticeList(els.publishedList, listsState.published, 'published_notices');
  renderNoticeList(els.draftList, listsState.drafts, 'draft_notices');

  // Keep local timestamps fresh if currently editing an existing item
  if (editorState.noticeId) {
    const active =
      listsState.published.find((n) => n.id === editorState.noticeId) ??
      listsState.drafts.find((n) => n.id === editorState.noticeId);
    if (active) {
      editorState.createdAt = active.createdAt ?? editorState.createdAt;
      editorState.publishedAt = active.publishedAt ?? editorState.publishedAt;
    }
  }
}

function wireEvents() {
  els.loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    clearStatus();
    els.loginSubmitBtn.disabled = true;
    try {
      await signInWithEmailAndPassword(
        auth,
        els.loginEmail.value.trim(),
        els.loginPassword.value
      );
      els.loginPassword.value = '';
    } catch (err) {
      showStatus(`Sign-in failed: ${err.message}`, 'error');
    } finally {
      els.loginSubmitBtn.disabled = false;
    }
  });

  els.signOutBtn.addEventListener('click', async () => {
    clearStatus();
    await signOut(auth);
  });

  els.tabs.forEach((tab) => {
    tab.addEventListener('click', () => switchTab(tab.dataset.tab));
  });

  els.newNoticeBtn.addEventListener('click', () => {
    resetEditor();
    switchTab('editor');
    clearStatus();
  });

  els.clearDeadlineBtn.addEventListener('click', () => {
    els.deadline.value = '';
    updatePreview();
  });

  els.previewBtn.addEventListener('click', () => {
    updatePreview();
    switchTab('preview');
  });

  els.backToEditorBtn.addEventListener('click', () => switchTab('editor'));
  els.saveDraftBtn.addEventListener('click', handleSaveDraft);
  els.publishBtn.addEventListener('click', handlePublish);
  els.previewPublishBtn.addEventListener('click', handlePublish);
  els.unpublishBtn.addEventListener('click', () => handleUnpublish());
  els.refreshListsBtn.addEventListener('click', async () => {
    clearStatus();
    try {
      await loadAllNotices();
      showStatus('Lists refreshed.', 'info');
    } catch (err) {
      showStatus(`Refresh failed: ${err.message}`, 'error');
    }
  });

  [els.headlineBn, els.summaryBn, els.agency, els.type, els.deadline, els.officialUrl, els.isDemo]
    .forEach((input) => input.addEventListener('input', updatePreview));
}

async function bootstrap() {
  wireEvents();

  let firebaseConfig;
  try {
    const mod = await import('./firebase-config.js');
    firebaseConfig = mod.firebaseConfig;
    if (!firebaseConfig?.projectId || firebaseConfig.projectId.startsWith('REPLACE_')) {
      throw new Error('Placeholder config detected');
    }
  } catch {
    els.configErrorSection.classList.remove('hidden');
    return;
  }

  const app = initializeApp(firebaseConfig);
  auth = getAuth(app);
  db = getFirestore(app);

  onAuthStateChanged(auth, async (user) => {
    clearStatus();
    els.authSection.classList.add('hidden');
    els.unauthorizedSection.classList.add('hidden');
    els.adminWorkspace.classList.add('hidden');
    els.signOutBtn.classList.add('hidden');

    if (!user) {
      resetEditor();
      els.authSection.classList.remove('hidden');
      return;
    }

    els.signOutBtn.classList.remove('hidden');
    els.ownerEmailDisplay.textContent = user.email ?? user.uid;

    // Verify owner authorization against Firestore rules by reading owner-only draft_notices.
    try {
      await loadAllNotices();
      els.adminWorkspace.classList.remove('hidden');
      syncEditorChrome();
    } catch (err) {
      if (err?.code === 'permission-denied') {
        els.unauthorizedUid.textContent = user.uid;
        els.unauthorizedSection.classList.remove('hidden');
      } else {
        showStatus(`Could not load notices: ${err.message}`, 'error');
        els.adminWorkspace.classList.remove('hidden');
      }
    }
  });
}

bootstrap();
