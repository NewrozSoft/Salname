import urllib.request
import urllib.parse
import json
import re
import os
import time
from concurrent.futures import ThreadPoolExecutor, as_completed

DIGIT_MAP = {
    '0': '٠', '1': '١', '2': '٢', '3': '٣', '4': '٤',
    '5': '٥', '6': '٦', '7': '٧', '8': '٨', '9': '٩'
}

PRE_REPLACEMENTS = {
    r'\bCemiyeta Tealiya Kurd\b': 'Komeleya Tealiya Kurd',
    r'\bCemiyeta Xoybûn\b': 'Komeleya Xoybûn',
    r'\bawistirî\b': 'nemsawî',
    r'\bAwistirî\b': 'Nemsawî',
    r'\bBZ\b': 'P.M.',
    r'\bB\.Z\.\b': 'P.M.',
}

POST_REPLACEMENTS = {
    r'\bnemsawî\b': 'نەمساوی',
    r'\bNemsawî\b': 'نەمساوی',
    r'\bKomeleya Tealiya Kurd\b': 'کۆمەڵەی تەعالیی کورد',
    r'\bKomeleya Xoybûn\b': 'کۆمەڵەی خۆیبوون',
    r'\bP\.M\.\b': 'پ.م',
    r'\bخانەنشین\b': 'نەمساوی',
    r'\(m\.\s*([\u0660-\u0669\d]+)\)': r'(کۆچی دوایی \1)',
    r'\(z\.\s*([\u0660-\u0669\d]+)\)': r'(لەدایکبوون \1)',
}

def to_sorani_digits(text):
    return ''.join(DIGIT_MAP.get(c, c) for c in text)

def pre_process_kurmanji(text):
    for pattern, replacement in PRE_REPLACEMENTS.items():
        text = re.sub(pattern, replacement, text)
    return text

def post_process_sorani(text):
    if not text:
        return ""

    for pattern, replacement in POST_REPLACEMENTS.items():
        text = re.sub(pattern, replacement, text)

    text = to_sorani_digits(text)
    text = re.sub(r'^(پ\.م\s*[\u0660-\u0669\d]+|[\u0660-\u0669\d]+)\s*[-–—]\s*', r'\1 – ', text)
    text = text.replace('ي', 'ی').replace('ك', 'ک')
    text = re.sub(r'\s+', ' ', text).strip()
    return text

def translate_single(text):
    url = f"https://translate.googleapis.com/translate_a/single?client=gtx&sl=kmr&tl=ckb&dt=t&q={urllib.parse.quote(text)}"
    req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)'})
    try:
        res = urllib.request.urlopen(req, timeout=10)
        data = json.loads(res.read())
        translated_parts = [part[0] for part in data[0] if part and part[0]]
        return ''.join(translated_parts)
    except Exception as e:
        return text

def process_batch_job(job):
    batch_index, batch_items = job
    lines = [item['Text'] for item in batch_items]
    processed_inputs = [pre_process_kurmanji(l) for l in lines]
    batch_str = '\n'.join(processed_inputs)
    url = f"https://translate.googleapis.com/translate_a/single?client=gtx&sl=kmr&tl=ckb&dt=t&q={urllib.parse.quote(batch_str)}"
    req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)'})

    results = []
    try:
        res = urllib.request.urlopen(req, timeout=15)
        data = json.loads(res.read())
        translated_parts = [part[0] for part in data[0] if part and part[0]]
        result_full = ''.join(translated_parts)
        trans_lines = result_full.split('\n')

        if len(trans_lines) == len(lines):
            raw_translations = trans_lines
        else:
            raw_translations = [translate_single(l) for l in processed_inputs]
    except Exception:
        raw_translations = [translate_single(l) for l in processed_inputs]

    for item, tr_raw in zip(batch_items, raw_translations):
        tr_sorani = post_process_sorani(tr_raw)
        event_obj = {
            "Month": item['Month'],
            "Day": item['Day'],
            "Category": item['Category'],
            "TextKurmanji": item['Text'],
            "TextSorani": tr_sorani
        }
        results.append(event_obj)

    return batch_index, results

def main():
    input_file = 'extracted_events.json'
    output_file = 'translated_events_sorani.json'

    with open(input_file, 'r', encoding='utf-8-sig') as f:
        events = json.load(f)

    existing_events = {}
    if os.path.exists(output_file):
        try:
            with open(output_file, 'r', encoding='utf-8') as f:
                loaded = json.load(f)
                for item in loaded:
                    key = (item['Month'], item['Day'], item['TextKurmanji'])
                    existing_events[key] = item
            print(f"Loaded existing {len(existing_events)} translated events.")
        except Exception as e:
            print(f"Could not load output file: {e}")

    batch_size = 25
    pending_jobs = []

    # Split remaining events into batches
    unprocessed_batches = []
    for i in range(0, len(events), batch_size):
        batch = events[i : i + batch_size]
        # Check if all items in batch are done
        batch_needed = [e for e in batch if (e['Month'], e['Day'], e['Text']) not in existing_events]
        if batch_needed:
            pending_jobs.append((i // batch_size, batch_needed))

    total_batches = (len(events) + batch_size - 1) // batch_size
    print(f"Total batches: {total_batches}, Pending batches to process: {len(pending_jobs)}")

    if not pending_jobs:
        print("All events are already translated!")
        return

    completed_count = len(existing_events)
    total_count = len(events)

    with ThreadPoolExecutor(max_workers=6) as executor:
        futures = {executor.submit(process_batch_job, job): job for job in pending_jobs}

        for future in as_completed(futures):
            job = futures[future]
            try:
                batch_idx, batch_results = future.result()
                for item in batch_results:
                    key = (item['Month'], item['Day'], item['TextKurmanji'])
                    existing_events[key] = item

                completed_count = len(existing_events)
                print(f"Completed batch {batch_idx + 1} | Progress: {completed_count} / {total_count} ({completed_count/total_count*100:.1f}%)")

                # Save checkpoint
                full_list = list(existing_events.values())
                with open(output_file, 'w', encoding='utf-8') as f:
                    json.dump(full_list, f, ensure_ascii=False, indent=2)
            except Exception as e:
                print(f"Job failed for batch {job[0]}: {e}")

    print("Parallel translation finished!")

if __name__ == '__main__':
    main()
