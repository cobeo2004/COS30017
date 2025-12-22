# See: https://bun.com/guides/ecosystem/docker
# use the official Bun image
# see all versions at https://hub.docker.com/r/oven/bun/tags
FROM oven/bun:1.3-slim AS base
WORKDIR /usr/src/app

# install dependencies into temp directory
# this will cache them and speed up future builds
FROM base AS install
RUN apt-get update && apt-get install -y openssl nodejs npm
RUN mkdir -p /temp/dev
COPY package.json bun.lock /temp/dev/
RUN cd /temp/dev && bun install --frozen-lockfile
RUN cd /temp/dev && bun i --save @nestjs/cli

# copy node_modules from temp directory
# then copy all (non-ignored) project files into the image
FROM base AS prerelease
RUN apt-get update && apt-get install -y openssl nodejs npm
COPY --from=install /usr/bin/openssl /usr/bin/openssl
COPY --from=install /temp/dev/node_modules node_modules
COPY . .

# [optional] tests & build
ENV NODE_ENV=production
RUN bun run prisma:gen

# copy production dependencies and source code into final image
FROM base AS release
# Copy openssl
COPY --from=prerelease /usr/bin/openssl /usr/bin/openssl
COPY --from=install /temp/dev/node_modules node_modules
COPY --from=prerelease /usr/src/app/src/ .
COPY --from=prerelease /usr/src/app/package.json .
COPY --from=prerelease /usr/src/app/prisma .
COPY --from=prerelease /usr/src/app/generated .

# run the app
USER bun
EXPOSE 3000/tcp
CMD ["sh", "-c", "bun run prisma:migrate && bun run start"]
