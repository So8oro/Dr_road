// magthread.h
#pragma once
#include <QThread>

class MagThread : public QThread {
    Q_OBJECT

public:
    void run() override;
    bool initMag();

signals:
    void sendAzimuth(int filtered_heading);
    void magConnect(bool connected);
};
