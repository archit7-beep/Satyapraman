const { createClient } = require('@supabase/supabase-js');

// REPLACE THESE WITH YOUR ACTUAL SUPABASE URL AND KEY IF NEEDED
const SUPABASE_URL = "https://volvrrexpalnnkhtmgmp.supabase.co"
const SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZvbHZycmV4cGFsbm5raHRtZ21wIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTA5MjM3NzMsImV4cCI6MjEwNjQ5OTc3M30.L26gkd2QODLaU6hBPfzJrS3htc2yl-D7a1XyNH8iKWE"

const supabase = createClient(SUPABASE_URL, SUPABASE_KEY);

async function main() {
  const { data, error } = await supabase.from('scans').select('presumptive_result');
  if (error) {
    console.error(error);
    return;
  }
  
  const counts = {};
  for (const row of data) {
    const val = row.presumptive_result;
    counts[val] = (counts[val] || 0) + 1;
  }
  
  console.log("Scans Presumptive Results:");
  console.log(JSON.stringify(counts, null, 2));
}

main();
