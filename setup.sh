#!/bin/bash
set -e

if [ -z "$DB_PASS" ]; then
    echo "DB_PASS is not set. Run: export DB_PASS=choose_a_password"
    exit 1
fi

sudo service mysql start || true

for file in 01_schema 02_seed 04_views 05_triggers 06_procedures; do
    echo "Running $file.sql ..."
    sudo mysql < sql/$file.sql
done

echo "Creating app user ..."
sudo mysql -e "CREATE USER IF NOT EXISTS 'ems_app'@'localhost' IDENTIFIED BY '$DB_PASS'; ALTER USER 'ems_app'@'localhost' IDENTIFIED BY '$DB_PASS'; GRANT ALL PRIVILEGES ON ems.* TO 'ems_app'@'localhost'; FLUSH PRIVILEGES;"

echo "Database ready."