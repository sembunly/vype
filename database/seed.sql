-- Development only. Accounts cannot authenticate: deliberately invalid password hashes.
BEGIN;
INSERT INTO users(id,username,email,password_hash,status) VALUES
('00000000-0000-7000-8000-000000000001','sem','sem@gmail.invalid','DISABLED_DEMO','ACTIVE'),
('00000000-0000-7000-8000-000000000002','bunly','bunly@gmail.invalid','DISABLED_DEMO','ACTIVE');
INSERT INTO user_profiles(user_id,display_name) SELECT id,initcap(username) FROM users WHERE email LIKE '%@example.invalid';
INSERT INTO user_settings(user_id) SELECT user_id FROM user_profiles;
INSERT INTO notification_preferences(user_id) SELECT user_id FROM user_profiles;
INSERT INTO follows(follower_id,following_id,status,accepted_at) VALUES ('00000000-0000-7000-8000-000000000001','00000000-0000-7000-8000-000000000002','ACCEPTED',now());
UPDATE user_profiles SET following_count=1 WHERE user_id='00000000-0000-7000-8000-000000000001';
UPDATE user_profiles SET followers_count=1 WHERE user_id='00000000-0000-7000-8000-000000000002';
INSERT INTO posts(id,user_id,post_type,caption) VALUES ('00000000-0000-7000-8000-000000000003','00000000-0000-7000-8000-000000000002','POST','Demo draft; no uploaded media');
INSERT INTO hashtags(name) VALUES ('vype');
INSERT INTO conversations(id,direct_user_low_id,direct_user_high_id,created_by) VALUES ('00000000-0000-7000-8000-000000000004','00000000-0000-7000-8000-000000000001','00000000-0000-7000-8000-000000000002','00000000-0000-7000-8000-000000000001');
INSERT INTO conversation_members(conversation_id,user_id) SELECT '00000000-0000-7000-8000-000000000004',id FROM users WHERE username IN ('alex','dara');
INSERT INTO messages(conversation_id,sender_id,client_message_id,message_type,content) VALUES ('00000000-0000-7000-8000-000000000004','00000000-0000-7000-8000-000000000001',uuidv7(),'TEXT','Welcome to VYPE');
UPDATE conversations SET last_message_at=now() WHERE id='00000000-0000-7000-8000-000000000004';
COMMIT;
