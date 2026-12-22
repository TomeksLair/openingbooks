ls | grep -v cache | parallel "cd {} ; echo {} ; git add . && git commit -m $HOSTNAME && git push origin HEAD"

ls | grep -v cache | parallel "cd {} ; git pull --ff-only || echo {}"


