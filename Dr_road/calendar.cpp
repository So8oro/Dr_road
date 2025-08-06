#include "calendar.h"

CalendarDialog::CalendarDialog(QWidget *parent) : QDialog(parent) {
    setWindowTitle("³¯Â¥ ¼±ÅÃ");

    calendar = new QCalendarWidget(this);
    calendar->setSelectedDate(QDate::currentDate());

    buttonBox = new QDialogButtonBox(QDialogButtonBox::Ok | QDialogButtonBox::Cancel, this);

    QVBoxLayout *layout = new QVBoxLayout(this);
    layout->addWidget(calendar);
    layout->addWidget(buttonBox);

    connect(buttonBox, &QDialogButtonBox::accepted, this, &QDialog::accept);
    connect(buttonBox, &QDialogButtonBox::rejected, this, &QDialog::reject);
}

QDate CalendarDialog::selectedDate() const {
    return calendar->selectedDate();
}
