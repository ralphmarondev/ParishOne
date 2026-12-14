docker build -t parish-one .
docker images

sleep 2

docker login
docker tag parish-one:latest ralphmaron/parish-one:latest
docker images 

sleep 2

docker push ralphmaron/parish-one:latest
echo "Done"

