# 单接口测试
ab -n 1000 -c 10 -p ./user_data.json -T "application/json" \
   -H "X-User-ID: 12345" \
   http://localhost:8080/api/users

# 完整业务流程测试
ab -n 500 -c 50 -p ./full_workflow.json -T "application/json" \
   -H "X-User-ID: 12345" \
   http://localhost:8080/workflow

# 高并发混合请求测试
ab -n 10000 -c 200 -p ./mixed_requests.json -T "application/json" \
   -H "X-User-ID: 12345" \
   http://localhost:8080/mixed
