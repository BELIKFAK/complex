ALTER USER 'sport'@'%' IDENTIFIED WITH mysql_native_password BY 'sportpass';
FLUSH PRIVILEGES;
SELECT user, host, plugin FROM mysql.user WHERE user = 'sport';
