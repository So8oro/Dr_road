// magthread.h
#pragma once
#include <QThread>

class MagThread : public QThread {
    Q_OBJECT

public:
    void run() override;
    explicit MagThread(QObject *parent = nullptr);  // ? Ãß°¡

    bool initMag();

private:
    int max_mx = INT_MIN;
    int min_mx = INT_MAX;
    int max_my = INT_MIN;
    int min_my = INT_MAX;

signals:
    void sendAzimuth(int filtered_heading);
    void magConnect(bool connected);
};
