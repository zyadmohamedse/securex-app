"""Export a phase Markdown guide to a readable, paginated PDF."""

from pathlib import Path
import argparse
import html
import re
import textwrap

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.platypus import KeepTogether, Paragraph, Preformatted, SimpleDocTemplate


def inline(text, source_dir):
    text = html.escape(text)
    def link(match):
        target = html.unescape(match.group(2))
        if "://" not in target:
            target = (source_dir / target).resolve().as_uri()
        return f'<link href="{html.escape(target, quote=True)}" color="#216b66">{match.group(1)}</link>'
    text = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", link, text)
    text = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", text)
    text = re.sub(r"`([^`]+)`", r'<font name="Courier" size="8">\1</font>', text)
    return text


def export(source, destination):
    phase = re.search(r"phase-(\d+)", source.stem)
    title = f"SecureX Phase {phase.group(1)} Learning Guide" if phase else "SecureX Learning Guide"
    styles = getSampleStyleSheet()
    styles.add(ParagraphStyle("GuideBody", fontName="Helvetica", fontSize=10, leading=14,
                              spaceAfter=7, splitLongWords=True, textColor=colors.HexColor("#252b2b")))
    styles.add(ParagraphStyle("GuideBullet", parent=styles["GuideBody"], leftIndent=12, firstLineIndent=-10))
    styles.add(ParagraphStyle("GuideCode", fontName="Courier", fontSize=8, leading=11,
                              backColor=colors.HexColor("#f0f3f3"), borderPadding=8, spaceAfter=10))
    styles["Heading1"].fontSize = 23
    styles["Heading1"].leading = 28
    styles["Heading1"].textColor = colors.HexColor("#722e43")
    for name in ("Heading2", "Heading3"):
        styles[name].textColor = colors.HexColor("#216b66")
        styles[name].spaceBefore = 14
        styles[name].spaceAfter = 7
        styles[name].keepWithNext = True

    story = []
    paragraph = []
    code = []
    in_code = False
    references_start = None

    def flush():
        if paragraph:
            text = " ".join(paragraph)
            style = styles["GuideBody"]
            if text.startswith("- "):
                text = "&#8226; " + inline(text[2:], source.parent)
                style = styles["GuideBullet"]
            elif re.match(r"^\d+\. ", text):
                text = inline(text, source.parent)
                style = styles["GuideBullet"]
            else:
                text = inline(text, source.parent)
            item = Paragraph(text, style)
            if text.startswith("File:") and text.endswith("</link>."):
                item.keepWithNext = True
            story.append(item)
            paragraph.clear()

    for line in source.read_text(encoding="utf-8").splitlines():
        if line.startswith("```"):
            flush()
            if in_code:
                wrapped = []
                for raw in code:
                    wrapped.extend(textwrap.wrap(raw, width=84, replace_whitespace=False, drop_whitespace=False) or [""])
                block = Preformatted("\n".join(wrapped), styles["GuideCode"])
                if story and isinstance(story[-1], Paragraph) and story[-1].style.name.startswith("Heading"):
                    story.append(KeepTogether([story.pop(), block]))
                else:
                    story.append(KeepTogether([block]))
                code.clear()
            in_code = not in_code
        elif in_code:
            code.append(line)
        elif line.startswith("#"):
            flush()
            depth = len(line) - len(line.lstrip("#"))
            if re.match(r"## \d+\. Remaining work and references$", line):
                references_start = len(story)
            story.append(Paragraph(inline(line[depth:].strip(), source.parent), styles[f"Heading{min(depth, 3)}"]))
        elif not line.strip():
            flush()
        elif line.startswith("- ") or re.match(r"^\d+\. ", line):
            flush()
            paragraph.append(line.strip())
        else:
            paragraph.append(line.strip())
    flush()
    if references_start is not None:
        story[references_start:] = [KeepTogether(story[references_start:])]

    def page_decoration(canvas, doc):
        canvas.saveState()
        canvas.setStrokeColor(colors.HexColor("#d4dcdc"))
        canvas.line(20 * mm, 16 * mm, A4[0] - 20 * mm, 16 * mm)
        canvas.setFont("Helvetica", 8)
        canvas.setFillColor(colors.HexColor("#627070"))
        canvas.drawString(20 * mm, 11 * mm, f"{title} | 2026-10-05")
        canvas.drawRightString(A4[0] - 20 * mm, 11 * mm, str(doc.page))
        canvas.restoreState()

    destination.parent.mkdir(parents=True, exist_ok=True)
    doc = SimpleDocTemplate(str(destination), pagesize=A4, rightMargin=20 * mm, leftMargin=20 * mm,
                            topMargin=18 * mm, bottomMargin=23 * mm, title=title,
                            author="SecureX", pageCompression=1)
    doc.build(story, onFirstPage=page_decoration, onLaterPages=page_decoration)
    print(f"Created {destination}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("source", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()
    export(args.source, args.destination)
