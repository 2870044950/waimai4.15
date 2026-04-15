-- KEYS: dish list
-- ARGV: amount

for i, key in ipairs(KEYS) do
    local stock = tonumber(redis.call('get', key))
    local requireNum = tonumber(ARGV[i])

    if stock == nil or stock < requireNum then
        return 0
    end
end

for i, key in ipairs(KEYS) do
    local requireNum = tonumber(ARGV[i])
    redis.call('decrby', key, requireNum)
end

return 1 -- 1 success