from flask import Flask, jsonify, request
from temperature_and_humidity import read_temperature_and_humidity
from touch_and_led import get_touch_state, set_led
from lcd import display_message
from servo import rotate_servo
from ultrasonic import measure_distance
from led import control_led

@app.route("/sensor/temp_humid", methods=["GET"])
def temp_humid():
    return jsonify(read_temperature_and_humidity())

@app.route("/sensor/touch", methods=["GET"])
def touch_status():
    return jsonify({"touched": bool(get_touch_state())})

@app.route("/led", methods=["POST"])
def led_control():
    pin = int(request.json.get("pin"))
    state = request.json.get("state")
    control_led(pin, state)
    return jsonify({"pin": pin, "state": state})

@app.route("/lcd", methods=["POST"])
def lcd_display():
    line1 = request.json.get("line1", "")
    line2 = request.json.get("line2", "")
    display_message(line1, line2)
    return jsonify({"status": "displayed"})

@app.route("/servo", methods=["POST"])
def servo_control():
    angle = int(request.json.get("angle", 90))
    rotate_servo(angle)
    return jsonify({"angle": angle})

@app.route("/distance", methods=["GET"])
def get_distance():
    return jsonify({"distance": measure_distance()})
