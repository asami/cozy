## SalesOrderV2Summary

### EXTENDS

OperationResult

### ATTRIBUTE

| name | type | multiplicity |
|------|------|--------------|
| id | string | 1 |
| revision | integer | 1 |
| orderNumber | string | 1 |
| total | integer | 1 |

## SalesOrderV2Detail

### EXTENDS

OperationResult

### ATTRIBUTE

| name | type | multiplicity |
|------|------|--------------|
| id | string | 1 |
| revision | integer | 1 |
| orderNumber | string | 1 |
| total | integer | 1 |
| lines | SalesOrderV2Line | * |

## SalesOrderV2Line

### ATTRIBUTE

| name | type | multiplicity |
|------|------|--------------|
| lineNo | integer | 1 |
| quantity | integer | 1 |
