-- Run this once in MySQL (Workbench or command line) before the first login.
-- It replaces the TEMP_HASH_REPLACE_LATER placeholders with real password hashes.
--   admin    -> password:  Admin@123
--   cashier  -> password:  Cashier@123
-- Change these passwords later.

USE evon_db;

UPDATE user_account SET password_hash = 'pbkdf2$120000$iDgcjskIRn5J5aL8uoUw0w==$nVaQjUvWdWP8tqGeygLwLi97G/y2bbYclua3WUvQNzA=' WHERE username = 'admin';
UPDATE user_account SET password_hash = 'pbkdf2$120000$qg2dXiacj5dbZdyoEkPhrQ==$mic/C5ZAIwtM9eAzXsMHaFl8jxzLs7nYjdbXPAD/Ink=' WHERE username = 'cashier';

SELECT user_id, username, role, status, LEFT(password_hash, 20) AS hash_start FROM user_account;
