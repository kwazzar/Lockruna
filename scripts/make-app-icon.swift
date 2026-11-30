// Renders the Lockruna app icon: a padlock with the letter L cut out of its body.
// Usage: swift make-app-icon.swift <out.png> <pixels> [foregroundContentScale]
// Without the scale argument the icon is opaque with the navy background baked in;
// with it (Android adaptive foreground) the mark is transparent outside the shape.
import Foundation
import CoreGraphics
import ImageIO
import UniformTypeIdentifiers

let args = CommandLine.arguments
let outPath = args[1]
let px = Int(args[2])!
let contentScale = args.count > 3 ? CGFloat(Double(args[3])!) : 1
let opaque = contentScale == 1

let navy = CGColor(srgbRed: 0.0588, green: 0.0784, blue: 0.1412, alpha: 1)
let magenta = CGColor(srgbRed: 0.8588, green: 0.2039, blue: 0.9490, alpha: 1)

let space = CGColorSpace(name: CGColorSpace.sRGB)!
let ctx = CGContext(
    data: nil, width: px, height: px, bitsPerComponent: 8, bytesPerRow: 0,
    space: space,
    bitmapInfo: (opaque ? CGImageAlphaInfo.noneSkipLast : CGImageAlphaInfo.premultipliedLast).rawValue
)!
ctx.interpolationQuality = .high
ctx.setAllowsAntialiasing(true)
ctx.scaleBy(x: CGFloat(px) / 1000, y: CGFloat(px) / 1000)
ctx.translateBy(x: 500, y: 500)
ctx.scaleBy(x: 1.12 * contentScale, y: 1.12 * contentScale)
ctx.translateBy(x: -500, y: -528.75)
ctx.translateBy(x: 0, y: 1000)
ctx.scaleBy(x: 1, y: -1)

if opaque {
    ctx.setFillColor(navy)
    ctx.fill(CGRect(x: -1000, y: -1000, width: 3000, height: 3000))
}

ctx.setStrokeColor(magenta)
ctx.setFillColor(magenta)
ctx.setLineCap(.round)
ctx.setLineJoin(.round)

// Shackle.
ctx.setLineWidth(125)
let shackle = CGMutablePath()
shackle.addArc(center: CGPoint(x: 500, y: 425), radius: 170,
               startAngle: .pi, endAngle: 0, clockwise: false)
ctx.addPath(shackle)
ctx.strokePath()

// Body.
ctx.addPath(CGPath(roundedRect: CGRect(x: 190, y: 415, width: 620, height: 450),
                   cornerWidth: 125, cornerHeight: 125, transform: nil))
ctx.fillPath()

// Letter L cut out of the body.
ctx.setLineWidth(135)
let letter = CGMutablePath()
letter.move(to: CGPoint(x: 410, y: 555))
letter.addLine(to: CGPoint(x: 410, y: 735))
letter.addLine(to: CGPoint(x: 600, y: 735))
ctx.addPath(letter)
if opaque {
    ctx.setStrokeColor(navy)
    ctx.strokePath()
} else {
    ctx.setBlendMode(.clear)
    ctx.strokePath()
    ctx.setBlendMode(.normal)
}

let image = ctx.makeImage()!
let url = URL(fileURLWithPath: outPath)
let dest = CGImageDestinationCreateWithURL(url as CFURL, UTType.png.identifier as CFString, 1, nil)!
CGImageDestinationAddImage(dest, image, nil)
guard CGImageDestinationFinalize(dest) else { fatalError("write failed: \(outPath)") }
print("wrote \(outPath) (\(px)x\(px))")
