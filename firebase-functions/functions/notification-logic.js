"use strict";

const TOPIC_JOB_UPDATES = "job_updates";
const CHANNEL_ID = "job_updates";
const NOTIFICATION_TITLE = "Chakri Barta";
const DELIVERIES_COLLECTION = "notification_deliveries";

function isAlreadyExistsError(err) {
  if (!err) return false;
  return (
    err.code === 6 ||
    err.code === "already-exists" ||
    err.code === "ALREADY_EXISTS"
  );
}

/**
 * Builds a public-only FCM message payload. Contains no private user or admin data.
 */
function buildFcmMessage({ noticeId, headlineBn, testToken = "" }) {
  const trimmedToken = typeof testToken === "string" ? testToken.trim() : "";
  const target = trimmedToken
    ? { token: trimmedToken }
    : { topic: TOPIC_JOB_UPDATES };

  return {
    ...target,
    notification: {
      title: NOTIFICATION_TITLE,
      body: headlineBn,
    },
    android: {
      priority: "high",
      notification: {
        channelId: CHANNEL_ID,
        tag: noticeId,
      },
    },
    data: {
      noticeId,
    },
  };
}

/**
 * Handles a newly created document in published_notices/{noticeId}.
 *
 * Guarantees & limits:
 * - Never sends for demo notices (isDemo === true) or missing headlines.
 * - Uses an atomic Firestore create() on notification_deliveries/{noticeId} to guard
 *   against duplicate trigger deliveries and unpublish->republish of the same notice ID.
 * - Because Cloud Functions event triggers are at-least-once and Firestore + FCM are
 *   separate systems, this provides best-effort deduplication, not mathematically
 *   guaranteed exactly-once delivery.
 */
async function processPublishedNoticeCreated({
  noticeId,
  data,
  db,
  messaging,
  testToken = "",
  allowTopic = false,
  logger = console,
  serverTimestamp = () => new Date().toISOString(),
}) {
  if (!noticeId || typeof noticeId !== "string") {
    logger.warn("Skipping event with missing noticeId");
    return { status: "skipped", reason: "missing_notice_id" };
  }

  const notice = data && typeof data === "object" ? data : {};

  if (notice.isDemo === true) {
    logger.info("Skipping demo notice", { noticeId });
    return { status: "skipped", reason: "demo_notice" };
  }

  const headlineBn =
    typeof notice.headlineBn === "string" ? notice.headlineBn.trim() : "";
  if (!headlineBn) {
    logger.warn("Skipping notice without headlineBn", { noticeId });
    return { status: "skipped", reason: "missing_headline" };
  }

  const trimmedToken = typeof testToken === "string" ? testToken.trim() : "";
  if (!trimmedToken && !allowTopic) {
    logger.info("Push disabled: configure a test token or explicitly enable public push", { noticeId });
    return { status: "skipped", reason: "push_disabled" };
  }

  const deliveryRef = db.collection(DELIVERIES_COLLECTION).doc(noticeId);

  try {
    await deliveryRef.create({
      noticeId,
      status: "sending",
      createdAt: serverTimestamp(),
    });
  } catch (err) {
    if (isAlreadyExistsError(err)) {
      logger.info("Duplicate or republished notice skipped", { noticeId });
      return { status: "skipped", reason: "duplicate_or_republished" };
    }
    throw err;
  }

  const mode = trimmedToken ? "test_token" : "topic";
  const message = buildFcmMessage({
    noticeId,
    headlineBn,
    testToken: trimmedToken,
  });

  try {
    const messageId = await messaging.send(message);
    await deliveryRef.update({
      status: "sent",
      mode,
      messageId,
      sentAt: serverTimestamp(),
    });
    logger.info("Push notification sent", { noticeId, mode, messageId });
    return { status: "sent", mode, messageId };
  } catch (err) {
    await deliveryRef.update({
      status: "failed",
      mode,
      error: String(err && err.message ? err.message : err),
      failedAt: serverTimestamp(),
    });
    logger.error("FCM send failed", { noticeId, mode, error: err });
    throw err;
  }
}

module.exports = {
  TOPIC_JOB_UPDATES,
  CHANNEL_ID,
  NOTIFICATION_TITLE,
  DELIVERIES_COLLECTION,
  isAlreadyExistsError,
  buildFcmMessage,
  processPublishedNoticeCreated,
};
