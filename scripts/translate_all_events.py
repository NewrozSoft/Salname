import urllib.request
import urllib.parse
import json
import re
import os
import time

DIGIT_MAP = {
    '0': '٠', '1': '١', '2': '٢', '3': '٣', '4': '٤',
    '5': '٥', '6': '٦', '7': '٧', '8': '٨', '9': '٩'
}

# Specific term mappings before/after translation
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
    r'\bخانەنشین\b': 'نەمساوی', # Fix mis-translation of awistirî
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

    # Convert all ASCII digits to Sorani Eastern Arabic numerals
    text = to_sorani_digits(text)

    # Standardize start of line formatting (Year – Text)
    # Match pattern like "١٩١٦ – " or "پ.م ٥٢١ – "
    text = re.sub(r'^(پ\.م\s*[\u0660-\u0669\d]+|[\u0660-\u0669\d]+)\s*[-–—]\s*', r'\1 – ', text)

    # Fix character variants (Arabic Kaf/Yeh -> Kurdish Kaf/Yeh)
    text = text.replace('ي', 'ی').replace('ك', 'ک')

    # Fix spacing around quotes or brackets if mangled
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
        print(f"Error translating single text: {e}")
        return text

def translate_batch(lines):
    if not lines:
        return []
    processed_inputs = [pre_process_kurmanji(l) for l in lines]
    batch_str = '\n'.join(processed_inputs)
    url = f"https://translate.googleapis.com/translate_a/single?client=gtx&sl=kmr&tl=ckb&dt=t&q={urllib.parse.quote(batch_str)}"
    req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)'})

    try:
        res = urllib.request.urlopen(req, timeout=15)
        data = json.loads(res.read())
        translated_parts = [part[0] for part in data[0] if part and part[0]]
        result_full = ''.join(translated_parts)
        trans_lines = result_full.split('\n')

        if len(trans_lines) == len(lines):
            return trans_lines
        else:
            # If batch splitting got messed up by newlines in text, fallback to single translation
            return [translate_single(l) for l in processed_inputs]
    except Exception as e:
        print(f"Batch request failed ({e}), falling back to single items...")
        return [translate_single(l) for l in processed_inputs]

def main():
    input_file = 'extracted_events.json'
    output_file = 'translated_events_sorani.json'

    with open(input_file, 'r', encoding='utf-8-sig') as f:
        events = json.load(f)

    translated_events = []
    if os.path.exists(output_file):
        try:
            with open(output_file, 'r', encoding='utf-8') as f:
                translated_events = json.load(f)
            print(f"Loaded existing {len(translated_events)} translated events.")
        except Exception as e:
            print(f"Could not load output file: {e}")
            translated_events = []

    done_count = len(translated_events)
    total_count = len(events)
    print(f"Starting translation: {done_count} / {total_count} completed.")

    batch_size = 20
    for i in range(done_count, total_count, batch_size):
        batch = events[i : i + batch_size]
        batch_texts = [item['Text'] for item in batch]

        translated_texts = translate_batch(batch_texts)

        for item, tr_raw in zip(batch, translated_texts):
            tr_sorani = post_process_sorani(tr_raw)
            event_obj = {
                "Month": item['Month'],
                "Day": item['Day'],
                "Category": item['Category'],
                "TextKurmanji": item['Text'],
                "TextSorani": tr_sorani
            }
            translated_events.append(event_obj)

        current_done = len(translated_events)
        print(f"Progress: {current_done} / {total_count} ({current_done/total_count*100:.1f}%)")

        # Save checkpoint after every batch
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(translated_events, f, ensure_ascii=False, indent=2)

        time.sleep(0.15) # Gentle pause for API rate limits

    print("All translations completed successfully!")

if __name__ == '__main__':
    main()
