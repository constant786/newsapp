"use strict";

const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { logger } = require("firebase-functions");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");
const { processPublishedNoticeCreated } = require("./notification-logic");

initializeApp();

const REGION = (process.env.FUNCTIONS_REGION || "asia-south1").trim();

/**
 * Triggers ONLY when a new document is created in published_notices/{noticeId}.
 * Does NOT trigger on drafts (draft_notices), updates/edits, deletes, or
 * notices already present in Firestore prior to deployment.
 */
exports.notifyOnPublishedNotice = onDocumentCreated(
  {
    document: "published_notices/{noticeId}",
    region: REGION,
  },
  async (event) => {
    const snap = event.data;
    if (!snap) return;

    await processPublishedNoticeCreated({
      noticeId: event.params.noticeId,
      data: snap.data(),
      db: getFirestore(),
      messaging: getMessaging(),
      testToken: process.env.TEST_FCM_TOKEN || "",
      allowTopic: process.env.ENABLE_PUBLIC_PUSH === "true",
      logger,
      serverTimestamp: () => FieldValue.serverTimestamp(),
    });
  }
);
