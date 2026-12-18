import { describe, it } from 'node:test';
import assert from 'node:assert/strict';
import {
  validateNoticeInput,
  buildNoticeDocument,
  normalizeDeadline,
  formatDeadlineDisplay,
  isValidHttpUrl,
} from '../public/notice-logic.js';

describe('Web Admin Notice Logic', () => {
  it('validates a complete notice with an explicit deadline', () => {
    const result = validateNoticeInput({
      headlineBn: 'এসএসসি সিজিএল ২০২৬ বিজ্ঞপ্তি প্রকাশিত',
      summaryBn: 'স্নাতক উত্তীর্ণ প্রার্থীদের জন্য অনলাইন আবেদন শুরু।\nঅফিশিয়াল ওয়েবসাইট থেকে আবেদন করা যাবে।',
      agency: 'SSC',
      type: 'RECRUITMENT',
      deadline: '2026-12-31',
      officialUrl: 'https://ssc.gov.in/notices/cgl-2026',
      isDemo: true,
    });

    assert.equal(result.valid, true);
    assert.deepEqual(result.errors, []);
    assert.equal(result.normalized.deadline, '2026-12-31');
    assert.equal(result.normalized.isDemo, true);
  });

  it('never guesses a missing deadline and stores null', () => {
    assert.equal(normalizeDeadline(''), null);
    assert.equal(normalizeDeadline('   '), null);
    assert.equal(normalizeDeadline(null), null);
    assert.equal(normalizeDeadline(undefined), null);

    const result = validateNoticeInput({
      headlineBn: 'ডব্লিউবিপিএসসি পরীক্ষার তারিখ ঘোষণা',
      summaryBn: 'প্রিলিমিনারি পরীক্ষার নতুন তারিখ প্রকাশিত হয়েছে।',
      agency: 'WBPSC',
      type: 'EXAM',
      deadline: '',
      officialUrl: 'https://psc.wb.gov.in/exam-date',
      isDemo: false,
    });

    assert.equal(result.valid, true);
    assert.equal(result.normalized.deadline, null);
    assert.equal(formatDeadlineDisplay(result.normalized.deadline), 'মূল বিজ্ঞপ্তিতে দেখুন');
  });

  it('rejects more than 2 lines in summary', () => {
    const result = validateNoticeInput({
      headlineBn: 'শিরোনাম',
      summaryBn: 'লাইন ১\nলাইন ২\nলাইন ৩',
      agency: 'RRB',
      type: 'RESULT',
      deadline: '',
      officialUrl: 'https://rrbcdg.gov.in/result',
      isDemo: false,
    });

    assert.equal(result.valid, false);
    assert.ok(result.errors.some((e) => e.includes('at most 2 lines')));
  });

  it('rejects invalid URLs and invalid notice types', () => {
    assert.equal(isValidHttpUrl('javascript:alert(1)'), false);
    assert.equal(isValidHttpUrl('ftp://example.com/file'), false);
    assert.equal(isValidHttpUrl('https://upsc.gov.in/notice'), true);

    const result = validateNoticeInput({
      headlineBn: 'শিরোনাম',
      summaryBn: 'সংক্ষিপ্ত বিবরণ',
      agency: 'UPSC',
      type: 'UNKNOWN',
      deadline: '31-12-2026',
      officialUrl: 'not-a-url',
      isDemo: false,
    });

    assert.equal(result.valid, false);
    assert.equal(result.errors.length, 3);
  });

  it('preserves existing publishedAt and createdAt when updating an already-published notice', () => {
    const originalCreated = { seconds: 1000 };
    const originalPublished = { seconds: 2000 };
    const nowToken = { _sentinel: 'SERVER_TIMESTAMP' };

    const doc = buildNoticeDocument(
      {
        headlineBn: 'হালনাগাদ শিরোনাম',
        summaryBn: 'হালনাগাদ বিবরণ',
        agency: 'SSC',
        type: 'ADMIT_CARD',
        deadline: null,
        officialUrl: 'https://ssc.gov.in/admit',
        isDemo: true,
      },
      {
        nowToken,
        existingCreatedAt: originalCreated,
        existingPublishedAt: originalPublished,
        forPublish: true,
      }
    );

    assert.deepEqual(doc.createdAt, originalCreated);
    assert.deepEqual(doc.publishedAt, originalPublished);
    assert.deepEqual(doc.updatedAt, nowToken);
    assert.equal(doc.deadline, null);
  });
});
