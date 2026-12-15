# This branch has moved to `main`

The `master` branch is no longer used. Development continues on
the [`main`](../../tree/main) branch.

To update a local clone:

```
git branch -m master main
git fetch origin --prune
git branch -u origin/main main
git remote set-head origin -a
```

If you have already pulled this commit into your local `master`, switch to the new branch instead:

```
git fetch origin
git switch main
git branch -D master
```
