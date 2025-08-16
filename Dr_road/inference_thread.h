// inference_thread.h
#pragma once
#include <QThread>
#include <QString>
#include "py_evaluator.h"

class InferenceThread : public QThread {
    Q_OBJECT
public:
    explicit InferenceThread(PyEvaluator* evaluator, QObject* parent=nullptr)
        : QThread(parent), evaluator_(evaluator) {}

signals:
    void inferenceDone(const QString& resultPath);

public slots:
    void runInference(const QString& inputPath);

protected:
    void run() override;  // ¡ç run() ¼±¾ð Ãß°¡(¸í½ÃÀû)

private:
    PyEvaluator* evaluator_;
};
