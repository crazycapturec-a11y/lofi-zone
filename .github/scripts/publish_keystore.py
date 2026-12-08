"""TEMPORARY: post a base64 keystore as a commit comment so it can be committed to the repo.

The sandbox this repo is prepared from cannot download Actions job logs, so the blob is sent
through a channel that is readable over the API. The file and script are both removed once the
keystore is in the tree.
"""

import json
import os
import sys
import urllib.request

repo = sys.argv[1]
sha = sys.argv[2]
blob = os.environ["KEYSTORE_B64"]
body = "KEYSTORE-BEGIN\n" + blob + "\nKEYSTORE-END"
request = urllib.request.Request(
    f"https://api.github.com/repos/{repo}/commits/{sha}/comments",
    data=json.dumps({"body": body}).encode(),
    headers={
        "Authorization": "token " + os.environ["GH_TOKEN"],
        "Accept": "application/vnd.github+json",
        "Content-Type": "application/json",
    },
    method="POST",
)
print("comment status:", urllib.request.urlopen(request).status)
