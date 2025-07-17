# lcd.py
from RPLCD.i2c import CharLCD

lcd = CharLCD('PCF8574', 0x27, port=1)

def display_message(line1="", line2=""):
    lcd.clear()
    lcd.write_string(line1)
    if line2:
        lcd.cursor_pos = (1, 0)
        lcd.write_string(line2)
