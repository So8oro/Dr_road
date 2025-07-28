// i2c_helper.h
#pragma once
#include <stdint.h>

bool i2c_init(const char *dev);               // ex: "/dev/i2c-1"
bool i2c_write_byte(uint8_t dev_addr, uint8_t reg, uint8_t data);
bool i2c_read_bytes(uint8_t dev_addr, uint8_t reg, uint8_t *buf, int len);
void i2c_close();
