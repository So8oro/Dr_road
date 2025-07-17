# touch_and_led.py
import RPi.GPIO as GPIO

GPIO.setmode(GPIO.BCM)
GPIO.setup(17, GPIO.IN)   # 터치센서
GPIO.setup(2, GPIO.OUT)   # LED

def get_touch_state():
    return GPIO.input(17)

def set_led(state: bool):
    GPIO.output(2, state)
