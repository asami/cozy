##### listDisplay

- VIEW :: SalesOrderV2ListView
- OPERATION :: SalesOrderService.listDisplay
- IMPLEMENTATION :: salesorder.application.DisplayRows.summary
- READ MODE :: list
- LIMIT FIELD :: limit
- MAX ROWS :: 64
- IDENTITY FIELD :: id

##### readDisplay

- VIEW :: SalesOrderV2DetailView
- OPERATION :: SalesOrderService.readDisplay
- IMPLEMENTATION :: salesorder.application.DisplayRows.detail
- TARGET ID :: orderId
