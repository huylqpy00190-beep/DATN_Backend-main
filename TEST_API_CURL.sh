#!/bin/bash

# Test API trực tiếp (thay YOUR_TOKEN bằng token thật)
curl -H "Authorization: Bearer YOUR_TOKEN" \
  http://localhost:8080/api/admin/product-variants/1 | json_pp

# Hoặc không cần format JSON:
# curl -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8080/api/admin/product-variants/1
