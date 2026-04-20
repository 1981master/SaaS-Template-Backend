SELECT flight_id, SUM(line_total) AS total_amount
FROM flight_services
WHERE flight_id = ?
GROUP BY flight_id;


SELECT fs.flight_id,
       fs.quantity,
       COALESCE(fs.unit_price, ac.price_in_usd, ast.price_in_currency, ar.rate) AS unit_price,
       fs.quantity * COALESCE(fs.unit_price, ac.price_in_usd, ast.price_in_currency, ar.rate) AS line_total
FROM flight_services fs
LEFT JOIN additional_charges ac ON fs.service_id = ac.service_id AND fs.flight_id = ac.contract_id
LEFT JOIN additional_stuff ast ON fs.service_id = ast.service_id AND fs.flight_id = ast.contract_id
LEFT JOIN aircraft_rates ar ON fs.service_id = ar.service_id AND fs.flight_id = ar.contract_id
WHERE fs.flight_id = ?;



SELECT s.id AS service_id, s.name,
       COALESCE(ac.price_in_usd, ast.price_in_currency, ar.rate, s.default_price) AS unit_price
FROM services s
LEFT JOIN additional_charges ac
       ON s.id = ac.service_id AND ac.contract_id = :contract_id
LEFT JOIN additional_stuff ast
       ON s.id = ast.service_id AND ast.contract_id = :contract_id
LEFT JOIN aircraft_rates ar
       ON s.id = ar.service_id AND ar.contract_id = :contract_id
WHERE s.is_active = TRUE;
