import AppKit
import Foundation

struct Arguments {
    let inputPath: String
    let outputPath: String
    let title: String
}

enum ArgumentError: Error {
    case invalidUsage
}

func parseArguments() throws -> Arguments {
    var inputPath: String?
    var outputPath: String?
    var title: String?

    var index = 1
    while index < CommandLine.arguments.count {
        let argument = CommandLine.arguments[index]
        switch argument {
        case "--input":
            index += 1
            guard index < CommandLine.arguments.count else { throw ArgumentError.invalidUsage }
            inputPath = CommandLine.arguments[index]
        case "--output":
            index += 1
            guard index < CommandLine.arguments.count else { throw ArgumentError.invalidUsage }
            outputPath = CommandLine.arguments[index]
        case "--title":
            index += 1
            guard index < CommandLine.arguments.count else { throw ArgumentError.invalidUsage }
            title = CommandLine.arguments[index]
        default:
            throw ArgumentError.invalidUsage
        }
        index += 1
    }

    guard let inputPath, let outputPath, let title else {
        throw ArgumentError.invalidUsage
    }

    return Arguments(inputPath: inputPath, outputPath: outputPath, title: title)
}

func savePng(imageRep: NSBitmapImageRep, outputPath: String) throws {
    guard let pngData = imageRep.representation(using: .png, properties: [:]) else {
        throw NSError(domain: "render-terminal-png", code: 1)
    }
    try pngData.write(to: URL(fileURLWithPath: outputPath))
}

do {
    let arguments = try parseArguments()
    let transcript = try String(contentsOfFile: arguments.inputPath, encoding: .utf8)

    let width: CGFloat = 1600
    let outerPadding: CGFloat = 36
    let terminalPadding: CGFloat = 32
    let headerHeight: CGFloat = 54
    let bodyTopPadding: CGFloat = 20

    let titleFont = NSFont.systemFont(ofSize: 19, weight: .semibold)
    let bodyFont = NSFont.monospacedSystemFont(ofSize: 25, weight: .regular)
    let paragraphStyle = NSMutableParagraphStyle()
    paragraphStyle.lineBreakMode = .byWordWrapping

    let titleAttributes: [NSAttributedString.Key: Any] = [
        .font: titleFont,
        .foregroundColor: NSColor(calibratedWhite: 0.94, alpha: 1.0)
    ]
    let bodyAttributes: [NSAttributedString.Key: Any] = [
        .font: bodyFont,
        .foregroundColor: NSColor(calibratedWhite: 0.94, alpha: 1.0),
        .paragraphStyle: paragraphStyle
    ]

    let bodyWidth = width - (outerPadding * 2) - (terminalPadding * 2)
    let transcriptRect = NSRect(x: 0, y: 0, width: bodyWidth, height: 10_000)
    let transcriptHeight = NSString(string: transcript).boundingRect(
        with: transcriptRect.size,
        options: [.usesLineFragmentOrigin, .usesFontLeading],
        attributes: bodyAttributes
    ).height

    let height = max(420, outerPadding * 2 + headerHeight + bodyTopPadding + transcriptHeight + terminalPadding)
    let imageSize = NSSize(width: width, height: height)

    guard let imageRep = NSBitmapImageRep(
        bitmapDataPlanes: nil,
        pixelsWide: Int(imageSize.width),
        pixelsHigh: Int(imageSize.height),
        bitsPerSample: 8,
        samplesPerPixel: 4,
        hasAlpha: true,
        isPlanar: false,
        colorSpaceName: .deviceRGB,
        bytesPerRow: 0,
        bitsPerPixel: 0
    ) else {
        throw NSError(domain: "render-terminal-png", code: 2)
    }

    NSGraphicsContext.saveGraphicsState()
    guard let context = NSGraphicsContext(bitmapImageRep: imageRep) else {
        throw NSError(domain: "render-terminal-png", code: 3)
    }
    NSGraphicsContext.current = context

    NSColor(calibratedRed: 0.07, green: 0.08, blue: 0.11, alpha: 1.0).setFill()
    NSBezierPath(rect: NSRect(origin: .zero, size: imageSize)).fill()

    let terminalRect = NSRect(
        x: outerPadding,
        y: outerPadding,
        width: width - outerPadding * 2,
        height: height - outerPadding * 2
    )

    let terminalPath = NSBezierPath(roundedRect: terminalRect, xRadius: 18, yRadius: 18)
    NSColor(calibratedRed: 0.10, green: 0.11, blue: 0.14, alpha: 1.0).setFill()
    terminalPath.fill()

    let headerRect = NSRect(
        x: terminalRect.minX,
        y: terminalRect.maxY - headerHeight,
        width: terminalRect.width,
        height: headerHeight
    )
    let headerPath = NSBezierPath(roundedRect: headerRect, xRadius: 18, yRadius: 18)
    NSColor(calibratedRed: 0.17, green: 0.19, blue: 0.24, alpha: 1.0).setFill()
    headerPath.fill()
    NSBezierPath(rect: NSRect(x: headerRect.minX, y: headerRect.minY, width: headerRect.width, height: 18)).fill()

    let dotColors = [
        NSColor(calibratedRed: 1.0, green: 0.37, blue: 0.33, alpha: 1.0),
        NSColor(calibratedRed: 1.0, green: 0.74, blue: 0.18, alpha: 1.0),
        NSColor(calibratedRed: 0.17, green: 0.80, blue: 0.44, alpha: 1.0)
    ]

    for (offset, color) in dotColors.enumerated() {
        let circleRect = NSRect(x: terminalRect.minX + 20 + CGFloat(offset * 18), y: headerRect.midY - 6, width: 12, height: 12)
        color.setFill()
        NSBezierPath(ovalIn: circleRect).fill()
    }

    let titleRect = NSRect(
        x: terminalRect.minX + 84,
        y: headerRect.minY + 14,
        width: terminalRect.width - 110,
        height: 24
    )
    NSString(string: arguments.title).draw(in: titleRect, withAttributes: titleAttributes)

    let bodyRect = NSRect(
        x: terminalRect.minX + terminalPadding,
        y: terminalRect.minY + terminalPadding,
        width: bodyWidth,
        height: terminalRect.height - headerHeight - bodyTopPadding - terminalPadding
    )
    NSString(string: transcript).draw(
        with: bodyRect,
        options: [.usesLineFragmentOrigin, .usesFontLeading],
        attributes: bodyAttributes
    )

    context.flushGraphics()
    NSGraphicsContext.restoreGraphicsState()

    try savePng(imageRep: imageRep, outputPath: arguments.outputPath)
} catch {
    fputs("Usage: swift render_terminal_png.swift --input <file> --output <file> --title <text>\n", stderr)
    exit(1)
}
