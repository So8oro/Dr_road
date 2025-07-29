// magthread.cpp
#include "magnetometer_handler.h"
#include "mag_module.h"
#include "i2c_helper.h"

bool MagThread::initMag() {
    if (!i2c_init("/dev/i2c-1") || !mag_init()) {
        emit magConnect(false);
        return false;
    }
    emit magConnect(true);
    return true;
}

void MagThread::run() {
    if (!i2c_init("/dev/i2c-1") || !mag_init()) {
        emit magConnect(false);
        return;
    }

    emit magConnect(true);


    while (true) {
        int16_t mx, my, mz;
        if (mag_read(mx, my, mz)) {
            emit newMagData(mx, my, mz);
        }
        msleep(100); // 10Hz
    }

    i2c_close();
}
