// Nonno's FTC number list, from the CSV files on the FTC's own page (plan 013; JC, 2026-12-29: the main path).
//
// ftc.gov refuses scripts (curl gets 404), so this runs in the browser: open
// https://www.ftc.gov/policy-notices/open-government/data-sets/do-not-call-data in Chrome, paste this file into the
// console (or run it with the browser tool) and wait. It reads every daily CSV the page lists (about a month), keeps
// per number only how many reports and from how many states, and downloads one file,
// nonno-ftc-numbers-<last day>.txt. Then: python3 scripts/ftc-numbers.py import ~/Downloads/nonno-ftc-numbers-*.txt
//
// Nothing else of a report leaves the page (no city, no reporter's area code). Same rule as the app: 3 reports or
// more, from 2 states or more.
(async () => {
  const MIN_REPORTS = 3;
  const MIN_STATES = 2;
  const links = [...new Set([...document.querySelectorAll('a[href]')]
    .map((a) => a.href)
    .filter((h) => /DNC_Complaint_Numbers_.*\.csv/i.test(h)))];
  const counts = new Map();
  const states = new Map();
  const days = [];
  for (const url of links) {
    const text = await (await fetch(url)).text();
    days.push(url.match(/(\d{4}-\d{2}-\d{2})/)[1]);
    for (const line of text.split('\n').slice(1)) {
      const cols = line.split(',');
      const raw = (cols[0] || '').replace(/\D/g, '');
      const n = raw.length === 11 && raw[0] === '1' ? raw.slice(1) : raw;
      // Same check as ReportedNumbers.key: 10 digits, area code and exchange never start with 0 or 1.
      if (n.length !== 10 || !/^[2-9]\d{2}[2-9]/.test(n)) continue;
      counts.set(n, (counts.get(n) || 0) + 1);
      const state = (cols[4] || '').trim();
      if (state) {
        if (!states.has(n)) states.set(n, new Set());
        states.get(n).add(state);
      }
    }
  }
  days.sort();
  const keep = [...counts]
    .filter(([n, c]) => c >= MIN_REPORTS && (states.get(n)?.size || 0) >= MIN_STATES)
    .map(([n, c]) => [n, c, states.get(n).size])
    .sort((a, b) => (a[0] < b[0] ? -1 : 1));
  const first = days[0];
  const last = days[days.length - 1];
  const body = `# FTC Do Not Call reported calls (ftc.gov/DNCData), ${first} to ${last}, ${days.length} daily files. `
    + `Unverified reports. Numbers reported ${MIN_REPORTS}+ times from ${MIN_STATES}+ states: number,reports,states\n`
    + keep.map((r) => r.join(',')).join('\n') + '\n';
  const a = document.createElement('a');
  a.href = URL.createObjectURL(new Blob([body], { type: 'text/plain' }));
  a.download = `nonno-ftc-numbers-${last}.txt`;
  document.body.appendChild(a);
  a.click();
  a.remove();
  console.log(`Nonno: ${keep.length} numbers from ${counts.size} reported, ${first} to ${last}, ${days.length} files.`);
})();
