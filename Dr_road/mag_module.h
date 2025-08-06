// mag_module.h
#ifndef MAG_MODULE_H
#define MAG_MODULE_H

#include <stdint.h>

bool mag_init();
bool mag_read(int16_t &mx, int16_t &my, int16_t &mz);
bool accel_read(int16_t &ax, int16_t &ay, int16_t &az);  // Ãß°¡

#endif
