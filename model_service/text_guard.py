"""Rule checks that run BEFORE the LSTM. The LSTM only learned "human vs computer-written",
so it has no idea what gibberish is."""
import re

WORD = re.compile(r"[a-z]+(?:'[a-z]+)?")


def _weird(w: str) -> bool:
    return (len(w) >= 20
            or (len(w) >= 4 and not re.search(r"[aeiouy]", w))
            or re.search(r"[^aeiouy']{6,}", w) is not None
            or re.search(r"(.)\1{3,}", w) is not None)


def check_text(text: str, vocab: set):
    """Returns (decision, reason), or None when the text is fine to send to the model."""
    letters = [c for c in text if c.isalpha()]
    if not letters:
        return "BLOCK", "gibberish"
    if sum(c.isascii() for c in letters) / len(letters) < 0.7:
        return "PENDING", "language"          # the model only understands English

    words = WORD.findall(text.lower().replace("’", "'"))
    n = len(words)
    if n == 0:
        return "BLOCK", "gibberish"
    known = sum(w in vocab or w.replace("'", "") in vocab for w in words) / n
    weird = sum(w not in vocab and _weird(w) for w in words) / n

    if (known < 0.5 and weird >= 0.5) or (n >= 3 and known < 0.25):
        return "BLOCK", "gibberish"
    if n >= 8 and len(set(words)) / n < 0.35:
        return "BLOCK", "spam"
    if n < 3:
        return "PENDING", "too_short"
    if known < 0.5:
        return "PENDING", "unknown_words"
    return None
