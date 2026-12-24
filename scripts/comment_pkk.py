import re

def process_file(file_path):
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    lines = content.splitlines()
    new_lines = []
    count = 0

    # Regex to match list.add(HistoricalEvent(...))
    for line in lines:
        if "list.add(HistoricalEvent(" in line:
            # Check if line contains pkk case-insensitively
            if re.search(r'pkk', line, re.IGNORECASE):
                if not line.strip().startswith("//"):
                    line = "    // " + line.lstrip()
                    count += 1
        new_lines.append(line)

    with open(file_path, 'w', encoding='utf-8') as f:
        f.write("\n".join(new_lines) + "\n")

    print(f"Commented out {count} lines containing 'pkk' in {file_path}")

if __name__ == "__main__":
    process_file("app/src/main/java/com/newrozSoft/rojhejmer/data/DiDirokeDeIroProvider.kt")
