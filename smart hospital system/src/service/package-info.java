/**
 * Service contracts (Layer 3). Owner: P1.
 *
 * Conventions every interface follows, so presenters handle results the same way everywhere:
 * <ul>
 *   <li>User-facing outcomes (success, bad input, refused rule, unauthorised) come back as a
 *       {@code Result<T>}. Reads are Results too, because the Secured proxy must be able to refuse them.</li>
 *   <li>Methods that change data declare {@code throws StorageException}: only they can touch a file.
 *       Reads work on the in-memory Stores and never throw it.</li>
 *   <li>Parameters are ids and small records from {@code service.dto}; presenters never build entities.</li>
 *   <li>Bad input is reported through {@code ValidationResult} inside the Result, never by an exception.</li>
 * </ul>
 */
package com.careflow.service;
