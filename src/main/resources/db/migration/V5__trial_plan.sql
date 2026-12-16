INSERT INTO plans (name, monthly_price, member_limit, active)
VALUES ('Trial', 0.00, 50, TRUE);

-- Jo businesses pehle se bane hain unko bhi trial de do
INSERT INTO subscriptions (business_id, plan_id, status, start_date, end_date)
SELECT b.id,
       (SELECT id FROM plans WHERE name = 'Trial'),
       'TRIAL',
       CURRENT_DATE,
       DATE_ADD(CURRENT_DATE, INTERVAL 14 DAY)
FROM businesses b
WHERE NOT EXISTS (SELECT 1 FROM subscriptions s WHERE s.business_id = b.id);