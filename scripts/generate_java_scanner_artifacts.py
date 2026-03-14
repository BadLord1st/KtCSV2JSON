#!/usr/bin/env python3

from __future__ import annotations

import fcntl
import os
import pty
import select
import struct
import subprocess
import tempfile
import termios
import time
import xml.etree.ElementTree as ET
import zipfile
from dataclasses import dataclass
from pathlib import Path
from xml.sax.saxutils import escape


ROOT = Path(__file__).resolve().parents[1]
SCREENSHOTS_DIR = ROOT / "artifacts" / "screenshots"
REPORT_PATH = ROOT / "artifacts" / "report" / "java-scanner-basics-workbook.docx"
RENDER_SCRIPT = ROOT / "scripts" / "render_terminal_png.swift"
JAVA_MAIN_CLASSES = ROOT / "build" / "classes" / "java" / "main"
EMU_PER_PIXEL = 9525


@dataclass(frozen=True)
class ExerciseArtifact:
    number: int
    title: str
    class_name: str
    run_task: str
    screenshot_name: str
    inputs: tuple[str, ...]
    prompts: tuple[str, ...]
    objective: str
    result_note: str

    @property
    def screenshot_path(self) -> Path:
        return SCREENSHOTS_DIR / self.screenshot_name

    @property
    def display_command(self) -> str:
        return f"./gradlew {self.run_task}"

    @property
    def java_command(self) -> list[str]:
        return ["java", "-cp", str(JAVA_MAIN_CLASSES), self.class_name]


EXERCISES: tuple[ExerciseArtifact, ...] = (
    ExerciseArtifact(
        number=1,
        title="Упражнение 1 — приветствие по имени",
        class_name="workbook.Exercise1GreetingApp",
        run_task="runExercise1Greeting",
        screenshot_name="01-greeting.png",
        inputs=("Анна Мария",),
        prompts=("Введите ваше имя: ",),
        objective="Считать полное имя строкой и вывести приветствие без потери внутренних пробелов.",
        result_note="Имя «Анна Мария» сохранено целиком и выведено в приветствии.",
    ),
    ExerciseArtifact(
        number=2,
        title="Упражнение 2 — сумма двух целых чисел",
        class_name="workbook.Exercise2SumApp",
        run_task="runExercise2Sum",
        screenshot_name="02-sum.png",
        inputs=("7", "5"),
        prompts=("Введите первое целое число: ", "Введите второе целое число: "),
        objective="Считать два целых числа и вывести их арифметическую сумму.",
        result_note="Для значений 7 и 5 корректно показана сумма 12.",
    ),
    ExerciseArtifact(
        number=3,
        title="Упражнение 3 — количество символов",
        class_name="workbook.Exercise3CharacterCountApp",
        run_task="runExercise3CharCount",
        screenshot_name="03-char-count.png",
        inputs=("a b",),
        prompts=("Введите строку: ",),
        objective="Считать строку целиком и посчитать количество символов вместе с пробелами.",
        result_note="Строка «a b» имеет длину 3, пробел учитывается как отдельный символ.",
    ),
    ExerciseArtifact(
        number=4,
        title="Упражнение 4 — смешанный ввод типов",
        class_name="workbook.Exercise4MixedTypesApp",
        run_task="runExercise4MixedTypes",
        screenshot_name="04-mixed-types.png",
        inputs=("Иван", "20", "1.82"),
        prompts=("Введите имя: ", "Введите возраст: ", "Введите рост в метрах: "),
        objective="Считать имя, возраст и рост, затем вывести сводку со всеми тремя значениями.",
        result_note="Сводка содержит имя, целочисленный возраст 20 и рост 1.82 м.",
    ),
    ExerciseArtifact(
        number=5,
        title="Упражнение 5 — чётное или нечётное",
        class_name="workbook.Exercise5EvenOddApp",
        run_task="runExercise5EvenOdd",
        screenshot_name="05-even-odd.png",
        inputs=("4",),
        prompts=("Введите целое число: ",),
        objective="Считать одно целое число и определить, чётное оно или нечётное.",
        result_note="Для числа 4 программа корректно сообщает, что оно чётное.",
    ),
    ExerciseArtifact(
        number=6,
        title="Упражнение 6 — максимум списка",
        class_name="workbook.Exercise6MaxOfListApp",
        run_task="runExercise6MaxOfList",
        screenshot_name="06-max-of-list.png",
        inputs=("5", "-3", "9", "9", "1", "0"),
        prompts=(
            "Введите количество чисел: ",
            "Введите число #1: ",
            "Введите число #2: ",
            "Введите число #3: ",
            "Введите число #4: ",
            "Введите число #5: ",
        ),
        objective="Считать положительное N, затем N целых чисел и вывести максимальное значение.",
        result_note="Для набора -3, 9, 9, 1, 0 программа корректно возвращает максимум 9.",
    ),
    ExerciseArtifact(
        number=7,
        title="Упражнение 7 — проверка пароля",
        class_name="workbook.Exercise7PasswordCheckApp",
        run_task="runExercise7PasswordCheck",
        screenshot_name="07-password-check.png",
        inputs=("Java123",),
        prompts=("Введите пароль: ",),
        objective="Сравнить введённый пароль с фиксированным значением Java123.",
        result_note="Точное совпадение Java123 даёт сообщение о разрешённом доступе.",
    ),
)


def ensure_build() -> None:
    subprocess.run(["./gradlew", "classes"], cwd=ROOT, check=True)


def normalize_terminal_text(raw: bytes) -> str:
    text = raw.decode("utf-8", errors="replace")
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    return text


def capture_transcript(exercise: ExerciseArtifact) -> str:
    master_fd, slave_fd = pty.openpty()
    fcntl.ioctl(slave_fd, termios.TIOCSWINSZ, struct.pack("HHHH", 40, 160, 0, 0))
    process = subprocess.Popen(
        exercise.java_command,
        cwd=ROOT,
        stdin=slave_fd,
        stdout=slave_fd,
        stderr=slave_fd,
        close_fds=True,
    )
    os.close(slave_fd)

    output = bytearray()
    sent_inputs = 0
    deadline = time.monotonic() + 15

    try:
        while True:
            ready, _, _ = select.select([master_fd], [], [], 0.1)
            if master_fd in ready:
                try:
                    chunk = os.read(master_fd, 4096)
                except OSError:
                    break
                if not chunk:
                    break
                output.extend(chunk)

                transcript = normalize_terminal_text(output)
                while (
                    sent_inputs < len(exercise.prompts)
                    and exercise.prompts[sent_inputs] in transcript
                ):
                    os.write(
                        master_fd, (exercise.inputs[sent_inputs] + "\n").encode("utf-8")
                    )
                    sent_inputs += 1

            if process.poll() is not None and not ready:
                break

            if time.monotonic() > deadline:
                process.kill()
                raise RuntimeError(f"Timed out while capturing {exercise.class_name}")
    finally:
        try:
            os.close(master_fd)
        except OSError:
            pass

    process.wait(timeout=5)
    transcript = normalize_terminal_text(output).strip()
    if sent_inputs != len(exercise.inputs):
        raise RuntimeError(f"Did not send all inputs for {exercise.class_name}")
    return transcript


def render_screenshot(exercise: ExerciseArtifact, transcript: str) -> None:
    screenshot_text = f"$ {exercise.display_command}\n{transcript}"
    with tempfile.NamedTemporaryFile(
        "w", encoding="utf-8", suffix=".txt", delete=False
    ) as handle:
        handle.write(screenshot_text)
        temp_path = Path(handle.name)

    try:
        subprocess.run(
            [
                "swift",
                str(RENDER_SCRIPT),
                "--input",
                str(temp_path),
                "--output",
                str(exercise.screenshot_path),
                "--title",
                exercise.title,
            ],
            cwd=ROOT,
            check=True,
        )
    finally:
        temp_path.unlink(missing_ok=True)


def png_dimensions(path: Path) -> tuple[int, int]:
    data = path.read_bytes()
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError(f"{path} is not a PNG file")
    width = int.from_bytes(data[16:20], "big")
    height = int.from_bytes(data[20:24], "big")
    return width, height


def make_paragraph(text: str, *, bold: bool = False) -> str:
    properties = "<w:b/>" if bold else ""
    preserve = (
        ' xml:space="preserve"' if text.startswith(" ") or text.endswith(" ") else ""
    )
    return (
        "<w:p><w:r>"
        f"<w:rPr>{properties}</w:rPr>"
        f"<w:t{preserve}>{escape(text)}</w:t>"
        "</w:r></w:p>"
    )


def make_image_paragraph(image_index: int, width_px: int, height_px: int) -> str:
    width_emu = width_px * EMU_PER_PIXEL
    height_emu = height_px * EMU_PER_PIXEL
    relationship_id = f"rId{image_index}"
    doc_pr_id = 100 + image_index
    return f"""
<w:p>
  <w:r>
    <w:drawing>
      <wp:inline distT="0" distB="0" distL="0" distR="0"
        xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing"
        xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
        xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture"
        xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
        <wp:extent cx="{width_emu}" cy="{height_emu}"/>
        <wp:docPr id="{doc_pr_id}" name="Screenshot {image_index}"/>
        <wp:cNvGraphicFramePr>
          <a:graphicFrameLocks noChangeAspect="1"/>
        </wp:cNvGraphicFramePr>
        <a:graphic>
          <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
            <pic:pic>
              <pic:nvPicPr>
                <pic:cNvPr id="{doc_pr_id}" name="Screenshot {image_index}"/>
                <pic:cNvPicPr/>
              </pic:nvPicPr>
              <pic:blipFill>
                <a:blip r:embed="{relationship_id}"/>
                <a:stretch><a:fillRect/></a:stretch>
              </pic:blipFill>
              <pic:spPr>
                <a:xfrm>
                  <a:off x="0" y="0"/>
                  <a:ext cx="{width_emu}" cy="{height_emu}"/>
                </a:xfrm>
                <a:prstGeom prst="rect"><a:avLst/></a:prstGeom>
              </pic:spPr>
            </pic:pic>
          </a:graphicData>
        </a:graphic>
      </wp:inline>
    </w:drawing>
  </w:r>
</w:p>
""".strip()


def build_document_xml() -> str:
    body_parts = [
        make_paragraph("Отчёт по проекту: Java Scanner Basics Workbook", bold=True),
        make_paragraph(
            "Проект содержит 7 независимых Java-консольных упражнений по java.util.Scanner."
        ),
        make_paragraph(
            "Все скриншоты ниже показывают prompts, введённые пользователем данные и итоговый результат выполнения."
        ),
    ]

    for image_index, exercise in enumerate(EXERCISES, start=1):
        sample_input = ", ".join(exercise.inputs)
        width_px, height_px = png_dimensions(exercise.screenshot_path)
        body_parts.extend(
            [
                make_paragraph(""),
                make_paragraph(exercise.title, bold=True),
                make_paragraph(f"Цель: {exercise.objective}"),
                make_paragraph(f"Команда запуска: {exercise.display_command}"),
                make_paragraph(f"Пример ввода: {sample_input}"),
                make_paragraph(
                    f"Скриншот: artifacts/screenshots/{exercise.screenshot_name}"
                ),
                make_paragraph(f"Результат: {exercise.result_note}"),
                make_image_paragraph(image_index, width_px, height_px),
            ]
        )

    body_parts.extend(
        [
            make_paragraph(""),
            make_paragraph("Заключение", bold=True),
            make_paragraph(
                "Все 7 упражнений снабжены воспроизводимыми PNG-скриншотами, а итоговый DOCX содержит встроенные изображения по каждому упражнению."
            ),
        ]
    )

    body_xml = "".join(body_parts)
    return f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document
  xmlns:wpc="http://schemas.microsoft.com/office/word/2010/wordprocessingCanvas"
  xmlns:mc="http://schemas.openxmlformats.org/markup-compatibility/2006"
  xmlns:o="urn:schemas-microsoft-com:office:office"
  xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"
  xmlns:m="http://schemas.openxmlformats.org/officeDocument/2006/math"
  xmlns:v="urn:schemas-microsoft-com:vml"
  xmlns:wp14="http://schemas.microsoft.com/office/word/2010/wordprocessingDrawing"
  xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing"
  xmlns:w10="urn:schemas-microsoft-com:office:word"
  xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"
  xmlns:w14="http://schemas.microsoft.com/office/word/2010/wordml"
  xmlns:wpg="http://schemas.microsoft.com/office/word/2010/wordprocessingGroup"
  xmlns:wpi="http://schemas.microsoft.com/office/word/2010/wordprocessingInk"
  xmlns:wne="http://schemas.microsoft.com/office/word/2006/wordml"
  xmlns:wps="http://schemas.microsoft.com/office/word/2010/wordprocessingShape"
  mc:Ignorable="w14 wp14">
  <w:body>
    {body_xml}
    <w:sectPr>
      <w:pgSz w:w="11906" w:h="16838"/>
      <w:pgMar w:top="1080" w:right="1080" w:bottom="1080" w:left="1080" w:header="708" w:footer="708" w:gutter="0"/>
    </w:sectPr>
  </w:body>
</w:document>
"""


def build_document_relationships() -> str:
    relationships = [
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>',
        '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">',
    ]
    for image_index, _exercise in enumerate(EXERCISES, start=1):
        relationships.append(
            f'<Relationship Id="rId{image_index}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/image{image_index}.png"/>'
        )
    relationships.append("</Relationships>")
    return "".join(relationships)


def build_content_types() -> str:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Default Extension="png" ContentType="image/png"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
</Types>
"""


def build_root_relationships() -> str:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>
"""


def build_core_properties() -> str:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties" xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:dcterms="http://purl.org/dc/terms/" xmlns:dcmitype="http://purl.org/dc/dcmitype/" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
  <dc:title>Java Scanner Basics Workbook</dc:title>
  <dc:subject>Workbook report</dc:subject>
  <dc:creator>OpenCode Programmer</dc:creator>
  <cp:keywords>Java, Scanner, Workbook</cp:keywords>
  <dc:description>DOCX-отчёт с встроенными скриншотами по 7 упражнениям.</dc:description>
</cp:coreProperties>
"""


def build_app_properties() -> str:
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties" xmlns:vt="http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes">
  <Application>OpenCode</Application>
  <DocSecurity>0</DocSecurity>
  <ScaleCrop>false</ScaleCrop>
  <HeadingPairs>
    <vt:vector size="2" baseType="variant">
      <vt:variant><vt:lpstr>Разделы</vt:lpstr></vt:variant>
      <vt:variant><vt:i4>9</vt:i4></vt:variant>
    </vt:vector>
  </HeadingPairs>
  <TitlesOfParts>
    <vt:vector size="9" baseType="lpstr">
      <vt:lpstr>Титульный блок</vt:lpstr>
      <vt:lpstr>Упражнение 1</vt:lpstr>
      <vt:lpstr>Упражнение 2</vt:lpstr>
      <vt:lpstr>Упражнение 3</vt:lpstr>
      <vt:lpstr>Упражнение 4</vt:lpstr>
      <vt:lpstr>Упражнение 5</vt:lpstr>
      <vt:lpstr>Упражнение 6</vt:lpstr>
      <vt:lpstr>Упражнение 7</vt:lpstr>
      <vt:lpstr>Заключение</vt:lpstr>
    </vt:vector>
  </TitlesOfParts>
  <Company>OpenCode</Company>
  <LinksUpToDate>false</LinksUpToDate>
  <SharedDoc>false</SharedDoc>
  <HyperlinksChanged>false</HyperlinksChanged>
  <AppVersion>1.0</AppVersion>
</Properties>
"""


def write_docx() -> None:
    with zipfile.ZipFile(REPORT_PATH, "w", compression=zipfile.ZIP_DEFLATED) as archive:
        archive.writestr("[Content_Types].xml", build_content_types())
        archive.writestr("_rels/.rels", build_root_relationships())
        archive.writestr("docProps/core.xml", build_core_properties())
        archive.writestr("docProps/app.xml", build_app_properties())
        archive.writestr("word/document.xml", build_document_xml())
        archive.writestr("word/_rels/document.xml.rels", build_document_relationships())
        for image_index, exercise in enumerate(EXERCISES, start=1):
            archive.write(
                exercise.screenshot_path, f"word/media/image{image_index}.png"
            )


def validate_docx() -> None:
    with zipfile.ZipFile(REPORT_PATH) as archive:
        names = set(archive.namelist())
        expected_media = {
            f"word/media/image{index}.png" for index in range(1, len(EXERCISES) + 1)
        }
        missing = expected_media - names
        if missing:
            raise RuntimeError(f"DOCX is missing embedded images: {sorted(missing)}")
        ET.fromstring(archive.read("word/document.xml"))
        ET.fromstring(archive.read("word/_rels/document.xml.rels"))


def main() -> None:
    SCREENSHOTS_DIR.mkdir(parents=True, exist_ok=True)
    REPORT_PATH.parent.mkdir(parents=True, exist_ok=True)
    ensure_build()

    for exercise in EXERCISES:
        transcript = capture_transcript(exercise)
        render_screenshot(exercise, transcript)

    write_docx()
    validate_docx()

    for exercise in EXERCISES:
        print(exercise.screenshot_path.relative_to(ROOT))
    print(REPORT_PATH.relative_to(ROOT))


if __name__ == "__main__":
    main()
