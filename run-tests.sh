#!/usr/bin/env bash
TOKEN=${1:-demo-token}
mvn -DTOKEN="$TOKEN" test
