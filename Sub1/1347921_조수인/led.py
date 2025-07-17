# led.py
import RPi.GPIO as GPIO

GPIO.setmode(GPIO.BCM)
PINS = [17, 27, 22]
for pin in PINS:
    GPIO.setup(pin, GPIO.OUT)

def control_led(pin: int, state: bool):
    if pin in PINS:
        GPIO.output(pin, state)
