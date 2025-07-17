# servo.py
import RPi.GPIO as GPIO
from time import sleep

GPIO.setmode(GPIO.BOARD)
GPIO.setup(12, GPIO.OUT)
p = GPIO.PWM(12, 50)
p.start(0)

def rotate_servo(angle: int):
    duty = 2.5 + (angle / 180.0) * 10
    p.ChangeDutyCycle(duty)
    sleep(1)
