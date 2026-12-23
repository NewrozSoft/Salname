import urllib.request
import urllib.parse
import json
import re

DIGIT_MAP = {
    '0': '٠', '1': '١', '2': '٢', '3': '٣', '4': '٤',
    '5': '٥', '6': '٦', '7': '٧', '8': '٨', '9': '٩'
}

def to_sorani_digits(text):
    return ''.join(DIGIT_MAP.get(c, c) for c in text)

def post_process_sorani(text):
    if not text:
        return ""

    # Normalize Sorani digits
    text = to_sorani_digits(text)

    # Fix year separator dash at start of string (e.g. "١٩١٦ - ", "١٩١٦–", "١٩١٦ -")
    text = re.sub(r'^(پ\.م\s*\d+|[\u0660-\u0669\d]+)\s*[-–—]\s*', r'\1 – ', text)

    # Fix BZ at start or inside text
    text = re.sub(r'\bBZ\b', 'پ.م', text)
    text = re.sub(r'\bB\.Z\.\b', 'پ.م', text)

    # Fix death/birth abbreviations in parentheses e.g. (م. ١٩٩٥) or (ز. ١٩٢٠)
    text = re.sub(r'\(m\.\s*([\u0660-\u0669\d]+)\)', r'(کۆچی دوایی \1)', text)
    text = re.sub(r'\(z\.\s*([\u0660-\u0669\d]+)\)', r'(لەدایکبوون \1)', text)

    # Normalize Arabic/Kurdish characters (Kurdish Yeh and Kaf)
    text = text.replace('ي', 'ی').replace('ك', 'ک')

    return text.strip()

def translate_batch(lines):
    batch_str = '\n'.join(lines)
    url = f"https://translate.googleapis.com/translate_a/single?client=gtx&sl=kmr&tl=ckb&dt=t&q={urllib.parse.quote(batch_str)}"
    req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)'})
    res = urllib.request.urlopen(req)
    data = json.loads(res.read())

    translated_parts = [part[0] for part in data[0] if part and part[0]]
    result_full = ''.join(translated_parts)
    trans_lines = result_full.split('\n')

    # Align line count
    if len(trans_lines) != len(lines):
        # Fallback to single translation if line count mismatch
        res_list = []
        for line in lines:
            u = f"https://translate.googleapis.com/translate_a/single?client=gtx&sl=kmr&tl=ckb&dt=t&q={urllib.parse.quote(line)}"
            r = urllib.request.Request(u, headers={'User-Agent': 'Mozilla/5.0'})
            d = json.loads(urllib.request.urlopen(r).read())
            t = ''.join([p[0] for p in d[0] if p and p[0]])
            res_list.append(t)
        return res_list

    return trans_lines

if __name__ == '__main__':
    with open('extracted_events.json', 'r', encoding='utf-8-sig') as f:
        events = json.load(f)

    sample = events[:20]
    texts = [e['Text'] for e in sample]
    translated = translate_batch(texts)

    for orig, tr in zip(sample, translated):
        processed = post_process_sorani(tr)
        print("KM:", orig['Text'])
        print("CK:", processed)
        print("-" * 60)
