-- Only insert test accounts in the disposable database after Flyway has run.
BEGIN;
DO $$
BEGIN
    IF current_database() <> 'checkout_test' THEN
        RAISE EXCEPTION 'Expected checkout_test';
    END IF;
END $$;

INSERT INTO ath_user (id, first_name, last_name, email, password, enabled, provider)
SELECT gen_random_uuid(), 'Test', 'Buyer', flow || '@example.invalid',
       '{bcrypt}$2a$10$0eUpSF2VKQYRineNVQNXveCPtGfXrY09XzmFnzP7WuJtqlvKqQMwO', true, 'manual'
FROM (VALUES ('direct'), ('cart')) AS accounts(flow)
WHERE NOT EXISTS (SELECT 1 FROM ath_user WHERE email = flow || '@example.invalid');

INSERT INTO ath_user_role (user_id, authority_id)
SELECT u.id, r.id FROM ath_user u CROSS JOIN ath_roles r
WHERE u.email IN ('direct@example.invalid', 'cart@example.invalid') AND r.role_code = 'ROLE_USER'
ON CONFLICT DO NOTHING;

INSERT INTO address (user_id, name, street, phone_number, province_code, province_name, ward_code, ward_name, is_default)
SELECT u.id, 'Test Buyer', '1 Test Street', '0900000001', '79', 'HCM', '26734', 'Test Ward', true
FROM ath_user u WHERE u.email IN ('direct@example.invalid', 'cart@example.invalid')
AND NOT EXISTS (SELECT 1 FROM address WHERE user_id = u.id);
COMMIT;
