-- Demo data: 3 invoices for different NITs with several lines each.
INSERT INTO invoices (id, nit, correlative, customer_name, status, issued_at, total_amount)
VALUES
  ('aaaaaaaa-0000-0000-0000-000000000001', '12345678', 1001, 'Tienda Don Lalo',          'EMITIDA', NOW() - INTERVAL '2 days', 540.00),
  ('aaaaaaaa-0000-0000-0000-000000000002', '12345678', 1002, 'Tienda Don Lalo',          'EMITIDA', NOW() - INTERVAL '1 day',  238.50),
  ('aaaaaaaa-0000-0000-0000-000000000003', '99887766', 5001, 'Distribuidora El Norte',    'EMITIDA', NOW() - INTERVAL '3 hours', 1290.00);

INSERT INTO invoice_lines (id, invoice_id, line_number, description, quantity, unit_price, line_total) VALUES
  ('bbbbbbbb-0000-0000-0000-000000000001', 'aaaaaaaa-0000-0000-0000-000000000001', 1, 'Botella de aceite 1L',  10, 30.00, 300.00),
  ('bbbbbbbb-0000-0000-0000-000000000002', 'aaaaaaaa-0000-0000-0000-000000000001', 2, 'Saco de azucar 5kg',     8, 30.00, 240.00),
  ('bbbbbbbb-0000-0000-0000-000000000003', 'aaaaaaaa-0000-0000-0000-000000000002', 1, 'Caja de galletas 24u',  15, 15.90, 238.50),
  ('bbbbbbbb-0000-0000-0000-000000000004', 'aaaaaaaa-0000-0000-0000-000000000003', 1, 'Producto especial',     30, 43.00, 1290.00);
