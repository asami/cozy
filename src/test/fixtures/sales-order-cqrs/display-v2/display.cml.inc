## LIST
screenId = "sales-order-v2-list"
definitionRevision = "1"
viewBindingId = "SalesOrderV2ListView"
title = "Sales orders"
detailTarget = "sales-order-v2-detail"

### ITEM-FIELDS

#### FIELD
id = "order-number"
label = "Order number"
role = "title"
bindingId = "orderNumber"
allowedKinds = ["text"]

#### FIELD
id = "total"
label = "Total"
role = "content"
bindingId = "total"
allowedKinds = ["number"]

## DETAIL
screenId = "sales-order-v2-detail"
definitionRevision = "1"
viewBindingId = "SalesOrderV2DetailView"
title = "Sales order"

### SECTIONS

#### SECTION
id = "order"

##### FIELDS

###### FIELD
id = "order-number"
label = "Order number"
role = "title"
bindingId = "orderNumber"
allowedKinds = ["text"]

###### FIELD
id = "total"
label = "Total"
role = "content"
bindingId = "total"
allowedKinds = ["number"]
