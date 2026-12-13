"""Print a surefire result summary as the last lines of the Travis log.

Lists every skipped test with its reason, then the totals. Exits non-zero when
any test failed or errored, or when no report was found.
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

report_dir = sys.argv[1] if len(sys.argv) > 1 else "target/surefire-reports"
files = sorted(glob.glob(os.path.join(report_dir, "TEST-*.xml")))
if not files:
    print("surefire summary: no reports found in %s" % report_dir)
    sys.exit(1)

total = failures = errors = skipped = 0
skips = []
for path in files:
    root = ET.parse(path).getroot()
    total += int(root.get("tests", 0))
    failures += int(root.get("failures", 0))
    errors += int(root.get("errors", 0))
    skipped += int(root.get("skipped", 0))
    for case in root.iter("testcase"):
        skip = case.find("skipped")
        if skip is not None:
            reason = skip.get("message") or (skip.text or "").strip() or "no reason given"
            skips.append("%s.%s: %s" % (case.get("classname"), case.get("name"), reason))

print("==== surefire summary (%d report files) ====" % len(files))
for line in skips:
    print("SKIPPED %s" % line)
passed = total - failures - errors - skipped
print("TOTAL: Tests run: %d, Passed: %d, Failures: %d, Errors: %d, Skipped: %d"
      % (total, passed, failures, errors, skipped))
sys.exit(1 if failures or errors else 0)
