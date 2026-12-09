create table salida (
    id       bigint generated always as identity primary key,
    destino  varchar(40) not null,
    codigo   char(3)     not null,
    sale     timestamp   not null
);

create table pase (
    id          uuid        primary key,
    salida_id   bigint      not null references salida (id),
    pasajero    varchar(60) not null,
    matricula   varchar(12),
    embarcado   timestamp
);
