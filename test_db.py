import urllib.request
import json
import ssl

SUPABASE_URL = "https://volvrrexpalnnkhtmgmp.supabase.co"
SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZvbHZycmV4cGFsbm5raHRtZ21wIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTA5MjM3NzMsImV4cCI6MjEwNjQ5OTc3M30.L26gkd2QODLaU6hBPfzJrS3htc2yl-D7a1XyNH8iKWE"

req = urllib.request.Request(f"{SUPABASE_URL}/rest/v1/scans?select=presumptive_result")
req.add_header('apikey', SUPABASE_KEY)
req.add_header('Authorization', f'Bearer {SUPABASE_KEY}')

ctx = ssl.create_default_context()
ctx.check_hostname = False
ctx.verify_mode = ssl.CERT_NONE

with urllib.request.urlopen(req, context=ctx) as response:
    data = json.loads(response.read().decode())
    counts = {}
    for row in data:
        val = row.get('presumptive_result')
        counts[val] = counts.get(val, 0) + 1
    import pprint
    pprint.pprint(counts)
