# touch.py
import RPi.GPIO as GPIO

pir_pin = 17
GPIO.setmode(GPIO.BCM)
GPIO.setup(pir_pin, GPIO.IN)

def get_motion():
    return GPIO.input(pir_pin)
