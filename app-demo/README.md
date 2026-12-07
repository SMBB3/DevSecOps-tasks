# demo-app: Spring Boot + GitLab CI + Docker на локальной ВМ

```
git push → GitLab: test → build (образ в Container Registry)
                              ↓ задачу забирает
                    GitLab Runner (ваш ПК, тег `local`)
                              ↓ SSH
                    ВМ Ubuntu + Docker → docker compose up -d
```

## 1. Ключ для деплоя
```
ssh-keygen -t ed25519 -f deploy_key -N ""
```
Получите `deploy_key` (приватный, пойдёт в GitLab) и `deploy_key.pub` (пойдёт на ВМ).
**Не коммитьте эти файлы.**

## 2. Создание ВМ (Multipass)
Откройте `vm/cloud-init.yaml`, вставьте содержимое `deploy_key.pub` вместо `PUBLIC_KEY_HERE`, затем:
```
multipass launch 24.04 --name cicd-vm --cpus 2 --memory 2G --disk 10G --cloud-init vm/cloud-init.yaml
multipass info cicd-vm        # запишите IPv4 — это VM_HOST
```
Подождите 2–3 минуты, пока cloud-init поставит Docker, и проверьте:
```
ssh -i deploy_key deploy@<IP> docker ps
```

## 3. Проект в GitLab
Создайте пустой проект на gitlab.com и запушьте туда содержимое этой папки (ветка `main`).
В Settings → CI/CD → Runners **выключите** Shared runners, иначе они будут пытаться брать задачи.

## 4. Переменные (Settings → CI/CD → Variables)
| Ключ | Значение | Флаги |
|---|---|---|
| `SSH_PRIVATE_KEY` | содержимое файла `deploy_key` целиком | Masked отключить (многострочный), Protected по желанию |
| `VM_HOST` | IP ВМ из шага 2 | |
| `VM_USER` | `deploy` | |

## 5. GitLab Runner на вашем ПК
1. Settings → CI/CD → Runners → **New project runner**, тег `local`, получите токен `glrt-...`.
2. Установите GitLab Runner (https://docs.gitlab.com/runner/install/) и Docker.
3. Зарегистрируйте:
```
gitlab-runner register --non-interactive --url https://gitlab.com \
  --token glrt-XXXX --executor docker \
  --docker-image alpine:3.20 --docker-privileged
gitlab-runner run
```
`--docker-privileged` нужен для сборки образов через docker:dind.

## 6. Запуск
Сделайте любой коммит в `main`. Во вкладке CI/CD → Pipelines пройдут стадии test → build → deploy.
Проверка:
```
curl http://<IP ВМ>:8080/hello      # Hello from CI/CD!
```

## Если что-то не работает
- **Джоба висит в Pending**: у раннера нет тега `local` или он не запущен.
- **deploy: connection timed out**: контейнер раннера не видит ВМ. Частая история на Windows/macOS.
  Решение: зарегистрируйте раннер с `--executor shell` (нужны Docker и Java на ПК) и уберите `image:`/`services:` из джоб.
- **Permission denied (publickey)**: приватный ключ в переменной скопирован не целиком или публичный не попал в cloud-init.
