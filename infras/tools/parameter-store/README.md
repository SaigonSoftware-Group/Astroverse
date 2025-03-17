# Script to change parameter store values

DO NOT PUSH .OUT FILES TO REPOSITORY

Default values:
```
FILE: default file : "$parameter_name.json"
```
Note: Parameter max size is 4096 (4kb)

```
chmod +x ./parameter-store.sh
```

## List parameters
Assume role
```
./parameter-store.sh -a list
```

## Get parameters
Assume role
```
./parameter-store.sh -a get -p [Parameter name] (Optional: -f [File to OUTPUT])
```

## Update parameters
Assume role
```
./parameter-store.sh -a update -p [Parameter name] (Optional: -f [File to OUTPUT])
```

## Search and Get parameter stores containing variable
Assume role
```
./parameter-store.sh -a search_var -v [Variable name]
```

## Update variable at all parameter stores
Assume role
```
./parameter-store.sh -a update_var -v [Variable name] -d [New data]
```

## Clear local files
Assume role
```
./parameter-store.sh -a clear
```