import requests

SUPABASE_URL = "https://volvrrexpalnnkhtmgmp.supabase.co"
SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZvbHZycmV4cGFsbm5raHRtZ21wIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTA5MjM3NzMsImV4cCI6MjEwNjQ5OTc3M30.L26gkd2QODLaU6hBPfzJrS3htc2yl-D7a1XyNH8iKWE"

headers = {
    "Authorization": f"Bearer {SUPABASE_KEY}",
    "apikey": SUPABASE_KEY,
    "Content-Type": "application/json"
}

# Fetch the record
res = requests.get(
    f"{SUPABASE_URL}/rest/v1/scans?id=eq.3638af22-75e4-4512-9f21-872a888d513d",
    headers=headers
)
print("GET record:", res.status_code, res.text)

# Patch the record
res2 = requests.patch(
    f"{SUPABASE_URL}/rest/v1/scans?id=eq.3638af22-75e4-4512-9f21-872a888d513d",
    headers=headers,
    json={"pdf_url": "https://example.com/test.pdf"}
)
print("PATCH record:", res2.status_code, res2.text)
