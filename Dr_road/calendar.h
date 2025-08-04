#ifndef CALENDAR_H
#define CALENDAR_H

#include <QDialog>
#include <QCalendarWidget>
#include <QDialogButtonBox>
#include <QVBoxLayout>

class CalendarDialog : public QDialog {
    Q_OBJECT

public:
    explicit CalendarDialog(QWidget *parent = nullptr);
    QDate selectedDate() const;

private:
    QCalendarWidget *calendar;
    QDialogButtonBox *buttonBox;
};

#endif // CALENDAR_H
