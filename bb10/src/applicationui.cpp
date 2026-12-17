#include "applicationui.hpp"

#include <bb/cascades/AbstractPane>
#include <bb/cascades/Application>
#include <bb/cascades/QmlDocument>
#include <bb/system/InvokeAction>
#include <bb/system/InvokeQueryTargetsReply>
#include <bb/system/InvokeQueryTargetsRequest>
#include <bb/system/InvokeRequest>
#include <bb/system/InvokeTarget>
#include <bb/system/InvokeTargetReply>

#include <QSet>
#include <QSettings>
#include <QUrl>
#include <QUrlQuery>

using namespace bb::cascades;
using namespace bb::system;

ApplicationUI::ApplicationUI(QObject *parent)
    : QObject(parent),
      m_targetsModel(new ArrayDataModel(this)),
      m_invokeManager(new InvokeManager(this))
{
    QSettings settings;
    m_manualTargetIds = settings.value("manualTargetIds").toStringList();

    QmlDocument *qml = QmlDocument::create("asset:///main.qml").parent(this);
    qml->setContextProperty("appCatalog", this);
    AbstractPane *root = qml->createRootObject<AbstractPane>();
    if (root) {
        root->setParent(this);
        Application::instance()->setScene(root);
    } else {
        setStatus("No se pudo cargar la interfaz del launcher.");
        return;
    }

    refreshTargets();
}

ArrayDataModel* ApplicationUI::targetsModel() const
{
    return m_targetsModel;
}

QString ApplicationUI::status() const
{
    return m_status;
}

void ApplicationUI::refreshTargets()
{
    InvokeQueryTargetsRequest request;
    request.setTargetTypes(InvokeTarget::Application);
    request.setAction("bb.action.OPEN");
    request.setActionType(InvokeAction::All);
    request.setMimeType(QString());

    InvokeQueryTargetsReply *reply = m_invokeManager->queryTargets(request);
    if (!reply) {
        setStatus("El sistema no pudo iniciar la consulta de apps.");
        return;
    }
    connect(reply, SIGNAL(finished()), this, SLOT(onTargetsQueryFinished()));
}

void ApplicationUI::setFilter(const QString &filter)
{
    m_filter = filter.trimmed();
    rebuildModel();
}

void ApplicationUI::addTargetId(const QString &targetId)
{
    const QString id = targetId.trimmed();
    if (id.isEmpty()) {
        setStatus("Escribe el ID de una app.");
        return;
    }
    if (!m_manualTargetIds.contains(id)) {
        m_manualTargetIds.append(id);
        QSettings settings;
        settings.setValue("manualTargetIds", m_manualTargetIds);
    }
    rebuildModel();
    setStatus("ID añadido. Si el target admite OPEN, aparecerá en el launcher.");
}

void ApplicationUI::openTarget(const QString &targetId, const QString &action)
{
    const QString id = targetId.trimmed();
    if (id.isEmpty()) {
        setStatus("El ID del target está vacío.");
        return;
    }

    InvokeRequest request;
    request.setTarget(id);
    request.setAction(action.isEmpty() ? "bb.action.OPEN" : action);
    InvokeTargetReply *reply = m_invokeManager->invoke(request);
    if (!reply) {
        setStatus("El sistema no aceptó abrir " + id + ".");
        return;
    }
    connect(reply, SIGNAL(finished()), this, SLOT(onInvocationFinished()));
    setStatus("Abriendo " + id + "…");
}

void ApplicationUI::searchGoogle(const QString &query)
{
    const QString text = query.trimmed();
    if (text.isEmpty()) {
        setStatus("Escribe algo para buscar en Google.");
        return;
    }

    QUrlQuery urlQuery;
    urlQuery.addQueryItem("q", text);
    QUrl url("https://www.google.com/search");
    url.setQuery(urlQuery);

    InvokeRequest request;
    request.setTarget("sys.browser");
    request.setAction("bb.action.OPEN");
    request.setUri(url);

    InvokeTargetReply *reply = m_invokeManager->invoke(request);
    if (!reply) {
        setStatus("No se pudo abrir el navegador del sistema.");
        return;
    }
    connect(reply, SIGNAL(finished()), this, SLOT(onInvocationFinished()));
}

void ApplicationUI::onTargetsQueryFinished()
{
    InvokeQueryTargetsReply *reply =
            qobject_cast<InvokeQueryTargetsReply *>(sender());
    if (!reply)
        return;

    if (reply->error()) {
        setStatus("El sistema no devolvió targets compatibles.");
        reply->deleteLater();
        return;
    }

    m_discoveredTargets.clear();
    QSet<QString> seenIds;
    const QList<InvokeAction> actions = reply->actions();
    for (int actionIndex = 0; actionIndex < actions.size(); ++actionIndex) {
        const InvokeAction action = actions.at(actionIndex);
        if (action.name() != "bb.action.OPEN")
            continue;

        const QList<InvokeTarget> targets = action.targets();
        for (int targetIndex = 0; targetIndex < targets.size(); ++targetIndex) {
            const InvokeTarget target = targets.at(targetIndex);
            const QString id = target.name();
            if (id.isEmpty() || seenIds.contains(id))
                continue;
            seenIds.insert(id);

            QVariantMap item;
            item.insert("id", id);
            item.insert("label", target.label().isEmpty() ? id : target.label());
            item.insert("icon", target.icon().toString());
            item.insert("action", action.name());
            m_discoveredTargets.append(item);
        }
    }

    reply->deleteLater();
    rebuildModel();
    setStatus(QString::number(m_discoveredTargets.size())
              + " targets compatibles encontrados. No representa necesariamente todas las apps instaladas.");
}

void ApplicationUI::onInvocationFinished()
{
    InvokeTargetReply *reply = qobject_cast<InvokeTargetReply *>(sender());
    if (!reply)
        return;

    if (reply->error())
        setStatus("El sistema rechazó la invocación. Comprueba el ID y la acción admitida.");
    else
        setStatus("Invocación enviada.");
    reply->deleteLater();
}

void ApplicationUI::rebuildModel()
{
    m_targetsModel->clear();
    QSet<QString> addedIds;
    const QString needle = m_filter.toLower();

    for (int i = 0; i < m_discoveredTargets.size(); ++i) {
        const QVariantMap item = m_discoveredTargets.at(i);
        const QString id = item.value("id").toString();
        const QString label = item.value("label").toString();
        if ((!needle.isEmpty()
             && !label.toLower().contains(needle)
             && !id.toLower().contains(needle))
                || addedIds.contains(id))
            continue;
        addedIds.insert(id);
        m_targetsModel->append(item);
    }

    for (int i = 0; i < m_manualTargetIds.size(); ++i) {
        const QString id = m_manualTargetIds.at(i);
        if (addedIds.contains(id)
                || (!needle.isEmpty() && !id.toLower().contains(needle)))
            continue;
        addedIds.insert(id);

        QVariantMap item;
        item.insert("id", id);
        item.insert("label", id);
        item.insert("icon", QString());
        item.insert("action", "bb.action.OPEN");
        m_targetsModel->append(item);
    }
}

void ApplicationUI::setStatus(const QString &status)
{
    if (m_status == status)
        return;
    m_status = status;
    emit statusChanged();
}
