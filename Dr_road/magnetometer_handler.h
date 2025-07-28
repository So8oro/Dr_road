// magthread.h
#pragma once
#include <QThread>

class MagThread : public QThread {
    Q_OBJECT

public:
    void run() override;

signals:
    void newMagData(int mx, int my, int mz);
};
