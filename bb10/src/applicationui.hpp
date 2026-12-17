#ifndef APPLICATIONUI_HPP
#define APPLICATIONUI_HPP

#include <QObject>
#include <QList>
#include <QStringList>
#include <QVariantMap>

#include <bb/cascades/ArrayDataModel>
#include <bb/system/InvokeManager>

namespace bb
{
namespace cascades
{
class AbstractPane;
}
namespace system
{
class InvokeQueryTargetsReply;
class InvokeTargetReply;
}
}

class ApplicationUI : public QObject
{
    Q_OBJECT
    Q_PROPERTY(bb::cascades::ArrayDataModel* targetsModel READ targetsModel CONSTANT)
    Q_PROPERTY(QString status READ status NOTIFY statusChanged)

public:
    explicit ApplicationUI(QObject *parent = 0);

    bb::cascades::ArrayDataModel* targetsModel() const;
    QString status() const;

    Q_INVOKABLE void refreshTargets();
    Q_INVOKABLE void setFilter(const QString &filter);
    Q_INVOKABLE void addTargetId(const QString &targetId);
    Q_INVOKABLE void openTarget(const QString &targetId, const QString &action);
    Q_INVOKABLE void searchGoogle(const QString &query);

signals:
    void statusChanged();

private slots:
    void onTargetsQueryFinished();
    void onInvocationFinished();

private:
    void rebuildModel();
    void setStatus(const QString &status);

    bb::cascades::ArrayDataModel *m_targetsModel;
    bb::system::InvokeManager *m_invokeManager;
    QList<QVariantMap> m_discoveredTargets;
    QStringList m_manualTargetIds;
    QString m_filter;
    QString m_status;
};

#endif
