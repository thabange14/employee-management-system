#!/bin/bash
set -e

sudo service mysql start || true

for file in 01_schema 02_seed 04_views 05_triggers 06_procedures; do
    echo "Running $file.sql ..."
    sudo mysql < sql/$file.sql
done

echo "Creating app user ..."
sudo mysql -e "CREATE USER IF NOT EXISTS 'ems_app'@'localhost' IDENTIFIED BY 'ems_pass123'; GRANT ALL PRIVILEGES ON ems.* TO 'ems_app'@'localhost'; FLUSH PRIVILEGES;"

echo "Database ready."