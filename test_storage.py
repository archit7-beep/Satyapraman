import requests

SUPABASE_URL = "https://volvrrexpalnnkhtmgmp.supabase.co"
SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZvbHZycmV4cGFsbm5raHRtZ21wIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTA5MjM3NzMsImV4cCI6MjEwNjQ5OTc3M30.L26gkd2QODLaU6hBPfzJrS3htc2yl-D7a1XyNH8iKWE"

headers = {
    "Authorization": f"Bearer {SUPABASE_KEY}",
    "apikey": SUPABASE_KEY,
    "Content-Type": "text/plain"
}

res1 = requests.post(
    f"{SUPABASE_URL}/storage/v1/object/evidence_images/test.txt",
    headers=headers,
    data="test"
)
print("images bucket:", res1.status_code, res1.text)

res2 = requests.post(
    f"{SUPABASE_URL}/storage/v1/object/evidence_pdfs/test.txt",
    headers=headers,
    data="test"
)
print("pdfs bucket:", res2.status_code, res2.text)
