
set names utf8mb4;

create database if not exists senamora
  character set utf8mb4
  collate utf8mb4_unicode_ci;

use senamora;

set foreign_key_checks = 0;
drop table if exists combinacoes;
drop table if exists curtidas;
drop table if exists usuarios_interesses;
drop table if exists interesses;
drop table if exists preferencias;
drop table if exists usuarios;
drop table if exists matches;
drop table if exists likes;
drop table if exists preferences;
drop table if exists user_interests;
drop table if exists interests;
drop table if exists users;
set foreign_key_checks = 1;

create table usuarios (
  id            bigint       not null auto_increment,
  nome          varchar(100) not null,
  email         varchar(150) not null,
  senha         varchar(255) not null,
  aniversario   date         not null,
  genero        varchar(20)  not null,
  cidade        varchar(100) not null,
  estado        varchar(2)   not null,
  unidade_senai varchar(100) not null,
  biografia     varchar(500) null,
  foto_url      varchar(255) null,
  status        varchar(20)  not null default 'ACTIVE',
  criado_em     datetime(6)  not null default current_timestamp(6),
  primary key (id),
  unique key uk_usuarios_email (email),
  key idx_usuarios_status (status),
  key idx_usuarios_genero (genero)
);

create table preferencias (
  id               bigint      not null auto_increment,
  usuario_id       bigint      not null,
  genero_preferido varchar(20) null default 'TODOS',
  idade_minima     int         null default 18,
  idade_maxima     int         null default 99,
  primary key (id),
  unique key uk_preferencias_usuario (usuario_id),
  constraint fk_preferencias_usuario
    foreign key (usuario_id) references usuarios (id) on delete cascade
);

create table interesses (
  id   bigint      not null auto_increment,
  nome varchar(50) not null,
  primary key (id),
  unique key uk_interesses_nome (nome)
);

create table usuarios_interesses (
  usuario_id   bigint not null,
  interesse_id bigint not null,
  primary key (usuario_id, interesse_id),
  key idx_ui_interesse (interesse_id),
  constraint fk_ui_usuario
    foreign key (usuario_id) references usuarios (id) on delete cascade,
  constraint fk_ui_interesse
    foreign key (interesse_id) references interesses (id) on delete cascade
);

create table curtidas (
  id         bigint      not null auto_increment,
  usuario_id bigint      not null,
  alvo_id    bigint      not null,
  acao       varchar(10) not null,
  criado_em  datetime(6) not null default current_timestamp(6),
  primary key (id),
  unique key uk_curtidas_usuario_alvo (usuario_id, alvo_id),
  key idx_curtidas_alvo (alvo_id),
  constraint fk_curtidas_usuario
    foreign key (usuario_id) references usuarios (id) on delete cascade,
  constraint fk_curtidas_alvo
    foreign key (alvo_id) references usuarios (id) on delete cascade
);

create table combinacoes (
  id           bigint      not null auto_increment,
  usuario_1_id bigint      not null,
  usuario_2_id bigint      not null,
  criado_em    datetime(6) not null default current_timestamp(6),
  primary key (id),
  unique key uk_combinacoes_usuarios (usuario_1_id, usuario_2_id),
  key idx_combinacoes_usuario2 (usuario_2_id),
  constraint fk_combinacoes_usuario1
    foreign key (usuario_1_id) references usuarios (id) on delete cascade,
  constraint fk_combinacoes_usuario2
    foreign key (usuario_2_id) references usuarios (id) on delete cascade
);

insert into interesses (nome) values
  ('Música'), ('Filmes'), ('Séries'), ('Viagens'), ('Culinária'),
  ('Esportes'), ('Academia'), ('Leitura'), ('Games'), ('Tecnologia'),
  ('Fotografia'), ('Animais'), ('Dança'), ('Arte'), ('Natureza');
