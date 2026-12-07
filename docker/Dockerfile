# Elias Mounerat - Phase 3
# Payara (le serveur) + le driver MySQL (le "traducteur" entre Java et MySQL)
FROM payara/server-full:latest

ADD --chown=payara:payara --chmod=644 \
    https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar \
    /opt/payara/appserver/glassfish/domains/domain1/lib/mysql-connector-j-9.7.0.jar

# Commandes lancées au démarrage de Payara : création du pool JDBC et de la ressource jdbc/CineRate
COPY --chown=payara:payara post-boot-commands.asadmin /opt/payara/config/post-boot-commands.asadmin

# Réglage réseau : permet d'envoyer de grosses réponses JSON (la liste des 1200 films)
COPY --chown=payara:payara pre-boot-commands.asadmin /opt/payara/config/pre-boot-commands.asadmin
