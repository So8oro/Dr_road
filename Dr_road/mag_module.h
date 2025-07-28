// mag_module.h
#pragma once
#include <stdint.h>

bool mag_init();  // ÃÊ±âÈ­
bool mag_read(int16_t &mx, int16_t &my, int16_t &mz); // µ¥ÀÌÅÍ ÀÐ±â
