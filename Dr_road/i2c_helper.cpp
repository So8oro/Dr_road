// i2c_helper.cpp
#include "i2c_helper.h"
#include <fcntl.h>
#include <unistd.h>
#include <sys/ioctl.h>
#include <linux/i2c-dev.h>
#include <QDebug>
static int fd = -1;

bool i2c_init(const char *dev) {
     qDebug() << "Trying to open device:" << dev;
    fd = open(dev, O_RDWR);
    if (fd < 0) {
            perror("Failed to open I2C device");
            return 0;
    }
    return 1;
}

bool i2c_write_byte(uint8_t dev_addr, uint8_t reg, uint8_t data) {
    if (ioctl(fd, I2C_SLAVE, dev_addr) < 0) return false;
    uint8_t buf[2] = {reg, data};
    return write(fd, buf, 2) == 2;
}

bool i2c_read_bytes(uint8_t dev_addr, uint8_t reg, uint8_t *buf, int len) {
    if (ioctl(fd, I2C_SLAVE, dev_addr) < 0) return false;
    if (write(fd, &reg, 1) != 1) return false;
    return read(fd, buf, len) == len;
}

void i2c_close() {
    if (fd >= 0) close(fd);
}
