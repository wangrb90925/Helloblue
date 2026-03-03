//
//  PulsatingButton.swift
//  HelloBlue
//
//  Created by Mac on 12/7/21.
//

import Foundation
import UIKit

class PulsatingButton: UIButton {
    
    let pulse1Layer: CAShapeLayer = {
        let shape = CAShapeLayer()
        shape.strokeColor = UIColor.clear.cgColor
        shape.lineWidth = 10
        shape.fillColor = UIColor(named: "PrimaryColor")!.withAlphaComponent(0.2).cgColor
        shape.lineCap = .round
        return shape
    }()
    
    let pulse2Layer: CAShapeLayer = {
        let shape = CAShapeLayer()
        shape.strokeColor = UIColor.clear.cgColor
        shape.lineWidth = 10
        shape.fillColor = UIColor(named: "PrimaryColor")!.withAlphaComponent(0.15).cgColor
        shape.lineCap = .round
        return shape
    }()
    
    let pulse3Layer: CAShapeLayer = {
        let shape = CAShapeLayer()
        shape.strokeColor = UIColor.clear.cgColor
        shape.lineWidth = 10
        shape.fillColor = UIColor(named: "PrimaryColor")!.withAlphaComponent(0.1).cgColor
        shape.lineCap = .round
        return shape
    }()
    
    let pulse4Layer: CAShapeLayer = {
        let shape = CAShapeLayer()
        shape.strokeColor = UIColor.clear.cgColor
        shape.lineWidth = 10
        shape.fillColor = UIColor(named: "PrimaryColor")!.withAlphaComponent(0.1).cgColor
        shape.lineCap = .round
        return shape
    }()

    var isPulsating: Bool = false
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        setupShapes()
    }

    required init?(coder aDecoder: NSCoder) {
        super.init(coder: aDecoder)
        setupShapes()
    }

    fileprivate func setupShapes() {
        setNeedsLayout()
        layoutIfNeeded()

        let backgroundLayer = CAShapeLayer()

        let circularPath = UIBezierPath(arcCenter: self.center, radius: bounds.size.height/2, startAngle: 0, endAngle: 2 * CGFloat.pi, clockwise: true)

        pulse1Layer.frame = bounds
        pulse1Layer.path = circularPath.cgPath
        pulse1Layer.position = self.center
        self.layer.addSublayer(pulse1Layer)
        
        pulse2Layer.frame = bounds
        pulse2Layer.path = circularPath.cgPath
        pulse2Layer.position = self.center
        self.layer.addSublayer(pulse2Layer)
        
        pulse3Layer.frame = bounds
        pulse3Layer.path = circularPath.cgPath
        pulse3Layer.position = self.center
        self.layer.addSublayer(pulse3Layer)
        
        pulse4Layer.frame = bounds
        pulse4Layer.path = circularPath.cgPath
        pulse4Layer.position = self.center
        self.layer.addSublayer(pulse4Layer)

        backgroundLayer.path = circularPath.cgPath
        backgroundLayer.lineWidth = 10
        backgroundLayer.fillColor = UIColor(named: "PrimaryColor")!.cgColor
        backgroundLayer.lineCap = .round
        self.layer.addSublayer(backgroundLayer)
        
        self.stopPluse()
    }
    
    func stopPluse() {
        self.layer.removeAllAnimations()
        self.pulse1Layer.removeAllAnimations()
        self.pulse2Layer.removeAllAnimations()
        self.pulse3Layer.removeAllAnimations()
        self.pulse4Layer.removeAllAnimations()
        
        let animation0 = CABasicAnimation(keyPath: "transform.scale")
        animation0.toValue = 1.25
        animation0.duration = 1.0
        animation0.timingFunction = CAMediaTimingFunction(name: .easeOut)
        animation0.autoreverses = true
        animation0.repeatCount = .infinity
        self.layer.add(animation0, forKey: "pulsing")
        
        self.isPulsating = false
    }
    
    func startPulse() {
        self.isPulsating = true
        
        let animation0 = CABasicAnimation(keyPath: "transform.scale")
        animation0.toValue = 1.125
        animation0.duration = 1.0
        animation0.timingFunction = CAMediaTimingFunction(name: .easeOut)
        animation0.autoreverses = true
        animation0.repeatCount = .infinity
        self.layer.add(animation0, forKey: "pulsing")
        
        let animation1 = CABasicAnimation(keyPath: "transform.scale")
        animation1.toValue = 1.25
        animation1.duration = 1.0
        animation1.timingFunction = CAMediaTimingFunction(name: .easeOut)
        animation1.autoreverses = true
        animation1.repeatCount = .infinity
        pulse1Layer.add(animation1, forKey: "pulsing")
        
        let animation2 = CABasicAnimation(keyPath: "transform.scale")
        animation2.toValue = 1.75
        animation2.duration = 1
        animation2.timingFunction = CAMediaTimingFunction(name: .easeOut)
        animation2.autoreverses = true
        animation2.repeatCount = .infinity
        pulse2Layer.add(animation2, forKey: "pulsing")
        
        let animation3 = CABasicAnimation(keyPath: "transform.scale")
        animation3.toValue = 2.5
        animation3.duration = 1
        animation3.timingFunction = CAMediaTimingFunction(name: .easeOut)
        animation3.autoreverses = true
        animation3.repeatCount = .infinity
        pulse3Layer.add(animation3, forKey: "pulsing")
        
        let animation4 = CABasicAnimation(keyPath: "transform.scale")
        animation4.toValue = 3.25
        animation4.duration = 1
        animation4.timingFunction = CAMediaTimingFunction(name: .easeOut)
        animation4.autoreverses = true
        animation4.repeatCount = .infinity
        pulse4Layer.add(animation3, forKey: "pulsing")
    }
    
}
