export const NOTICE_TYPES = [
  { value: 'RECRUITMENT', labelEn: 'Recruitment', labelBn: 'নিয়োগ' },
  { value: 'ADMIT_CARD', labelEn: 'Admit Card', labelBn: 'অ্যাডমিট কার্ড' },
  { value: 'EXAM', labelEn: 'Exam', labelBn: 'পরীক্ষা' },
  { value: 'RESULT', labelEn: 'Result', labelBn: 'ফলাফল' },
];

export const VALID_NOTICE_TYPE_VALUES = new Set(NOTICE_TYPES.map((t) => t.value));

const ISO_DATE_RE = /^\d{4}-\d{2}-\d{2}$/;

export function getNoticeTypeMeta(type) {
  return NOTICE_TYPES.find((t) => t.value === type) ?? NOTICE_TYPES[0];
}

export function normalizeDeadline(rawDeadline) {
  if (rawDeadline === null || rawDeadline === undefined) {
    return null;
  }
  const trimmed = String(rawDeadline).trim();
  if (trimmed === '') {
    return null;
  }
  return trimmed;
}

export function isValidHttpUrl(rawUrl) {
  if (typeof rawUrl !== 'string') return false;
  const trimmed = rawUrl.trim();
  if (!trimmed) return false;
  try {
    const parsed = new URL(trimmed);
    return parsed.protocol === 'https:' || parsed.protocol === 'http:';
  } catch {
    return false;
  }
}

export function validateNoticeInput(input) {
  const errors = [];

  const headlineBn = String(input?.headlineBn ?? '').trim();
  const summaryBn = String(input?.summaryBn ?? '').trim();
  const agency = String(input?.agency ?? '').trim();
  const type = String(input?.type ?? '').trim();
  const deadline = normalizeDeadline(input?.deadline);
  const officialUrl = String(input?.officialUrl ?? '').trim();
  const isDemo = Boolean(input?.isDemo);

  if (!headlineBn) {
    errors.push('Bengali headline is required.');
  } else if (headlineBn.length > 240) {
    errors.push('Bengali headline must be 240 characters or fewer.');
  }

  if (!summaryBn) {
    errors.push('Two-line Bengali summary is required.');
  } else if (summaryBn.length > 500) {
    errors.push('Summary must be 500 characters or fewer.');
  } else {
    const nonEmptyLines = summaryBn
      .split(/\r?\n/)
      .map((line) => line.trim())
      .filter(Boolean);
    if (nonEmptyLines.length > 2) {
      errors.push('Keep the summary to at most 2 lines.');
    }
  }

  if (!agency) {
    errors.push('Agency name is required.');
  } else if (agency.length > 120) {
    errors.push('Agency name must be 120 characters or fewer.');
  }

  if (!VALID_NOTICE_TYPE_VALUES.has(type)) {
    errors.push('Select a valid notice type (Recruitment, Admit Card, Exam, Result).');
  }

  if (deadline !== null && !ISO_DATE_RE.test(deadline)) {
    errors.push('Deadline must be blank or a valid YYYY-MM-DD date.');
  }

  if (!isValidHttpUrl(officialUrl)) {
    errors.push('Official notice URL must be a valid http:// or https:// link.');
  }

  return {
    valid: errors.length === 0,
    errors,
    normalized: {
      headlineBn,
      summaryBn,
      agency,
      type,
      deadline, // null when omitted; never guessed
      officialUrl,
      isDemo,
    },
  };
}

export function buildNoticeDocument(normalized, { nowToken, existingCreatedAt = null, existingPublishedAt = null, forPublish = false }) {
  const payload = {
    headlineBn: normalized.headlineBn,
    summaryBn: normalized.summaryBn,
    agency: normalized.agency,
    type: normalized.type,
    deadline: normalized.deadline, // strictly null if missing
    officialUrl: normalized.officialUrl,
    isDemo: Boolean(normalized.isDemo),
    createdAt: existingCreatedAt ?? nowToken,
    updatedAt: nowToken,
  };

  if (forPublish) {
    payload.publishedAt = existingPublishedAt ?? nowToken;
  } else if (existingPublishedAt !== null) {
    payload.publishedAt = existingPublishedAt;
  }

  return payload;
}

export function formatDeadlineDisplay(deadline) {
  if (!deadline) {
    return 'মূল বিজ্ঞপ্তিতে দেখুন';
  }
  return deadline;
}
