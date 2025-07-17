import time

device0 = "/sys/bus/iio/devices/iio:device0"

def read_temperature_and_humidity():
    def read_first_line(filename):
        try:
            with open(filename, "rt") as f:
                return True, int(f.readline())
        except:
            return False, -1

    Flag, Temperature = read_first_line(device0 + "/in_temp_input")
    Flag2, Humidity = read_first_line(device0 + "/in_humidityrelative_input")

    return {
        "temperature": round(Temperature / 1000.0, 2) if Flag else None,
        "humidity": round(Humidity / 1000.0, 2) if Flag2 else None
    }

try:
    while True:
        Flag, Temperature = readFirstLine(device0 + "/in_temp_input")
        print("Temperature:", end="")
        if Flag:
            print(Temperature / 1000.0, "\u2103", end="\t")
        else:
            print("N.A.", end="\t")
        
        Flag, Humidity = readFirstLine(device0 + "/in_humidityrelative_input")
        print("Humidity:", end="")
        if Flag:
            print(Humidity / 1000.0, "%")
        else:
            print("N.A.")
        
        time.sleep(2.0)
except KeyboardInterrupt:
    pass
